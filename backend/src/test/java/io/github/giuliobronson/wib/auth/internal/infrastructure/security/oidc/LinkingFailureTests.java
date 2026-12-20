package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.googleSub;
import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.identity;
import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.login;
import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.uniqueEmail;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import io.github.giuliobronson.wib.TestPostgres;
import io.github.giuliobronson.wib.auth.internal.domain.entities.Identity;
import io.github.giuliobronson.wib.auth.internal.repositories.IdentityRepository;
import io.github.giuliobronson.wib.auth.internal.repositories.UserRepository;
import io.github.giuliobronson.wib.auth.internal.services.UserService;

/**
 * Spec scenario "Falha ao vincular": the login is refused with {@code login-failed} and nothing
 * is persisted. Runs without a test transaction so that {@link UserService}'s commit/rollback
 * is the real one; the data created is deleted afterwards.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ TestPostgres.class, UserService.class })
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class LinkingFailureTests {

	@Autowired
	UserService userService;

	@Autowired
	UserRepository users;

	@MockitoSpyBean
	IdentityRepository identities;

	@Autowired
	JdbcTemplate jdbc;

	final List<String> createdEmails = new ArrayList<>();

	@AfterEach
	void deleteCreatedData() {
		for (var email : createdEmails) {
			jdbc.update("delete from identities where user_id in (select id from users where lower(email) = lower(?))", email);
			jdbc.update("delete from users where lower(email) = lower(?)", email);
		}
	}

	@Test
	void moreThanOneCandidateIsRefusedWithoutPersisting() {
		var email = newEmail();
		insertUser(email);
		insertUser(email.toUpperCase());
		var sub = googleSub();

		assertThatThrownBy(() -> login(userService, identity(sub, email, true, "Jane Doe")))
			.isInstanceOfSatisfying(OAuth2AuthenticationException.class,
					e -> assertThat(e.getError().getErrorCode()).isEqualTo(LoginError.LOGIN_FAILED.code()));

		assertThat(identities.findByAuth0Sub(sub)).isEmpty();
		assertThat(users.findAllByEmail(email)).hasSize(2);
	}

	@Test
	void databaseErrorRollsBackTheTransaction() {
		var email = newEmail();
		var usersSeenBeforeError = new AtomicInteger();
		doAnswer(invocation -> {
			// The new user has already been written in this transaction when the identity fails.
			users.flush();
			usersSeenBeforeError.set(users.findAllByEmail(email).size());
			throw new DataIntegrityViolationException("simulated error while saving the identity");
		}).when(identities).save(any(Identity.class));

		var sub = googleSub();
		assertThatThrownBy(() -> login(userService, identity(sub, email, true, "Jane Doe")))
			.isInstanceOfSatisfying(OAuth2AuthenticationException.class, e -> {
				assertThat(e.getError().getErrorCode()).isEqualTo(LoginError.LOGIN_FAILED.code());
				assertThat(e).hasCauseInstanceOf(DataIntegrityViolationException.class);
			});

		assertThat(usersSeenBeforeError).hasValue(1);
		assertThat(users.findAllByEmail(email)).isEmpty();
		assertThat(identities.findByAuth0Sub(sub)).isEmpty();
	}

	String newEmail() {
		var email = uniqueEmail();
		createdEmails.add(email);
		return email;
	}

	void insertUser(String email) {
		var now = Timestamp.from(Instant.now());
		jdbc.update("insert into users (id, email, name, created_at, last_login_at) values (?, ?, ?, ?, ?)",
				UUID.randomUUID(), email, "Jane Doe", now, now);
	}

}
