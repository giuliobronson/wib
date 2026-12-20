package io.github.giuliobronson.wib.auth.internal.repositories;

import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.passwordSub;
import static io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Logins.uniqueEmail;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import io.github.giuliobronson.wib.TestPostgres;
import io.github.giuliobronson.wib.auth.internal.domain.entities.Identity;
import io.github.giuliobronson.wib.auth.internal.domain.entities.User;

/**
 * Runs against the {@link TestPostgres} database, with the Flyway schema and {@code ddl-auto=validate}.
 * Each test runs in a transaction that is rolled back at the end.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestPostgres.class)
class UserRepositoriesTests {

	@Autowired
	TestEntityManager em;

	@Autowired
	UserRepository users;

	@Autowired
	IdentityRepository identities;

	@Test
	void findsIdentityByAuth0Sub() {
		var now = Instant.now();
		var user = em.persist(new User(uniqueEmail(), "Jane Doe", now));
		var sub = passwordSub();
		em.persist(new Identity(user, sub, user.getEmail(), now));
		em.flush();
		em.clear();

		var found = identities.findByAuth0Sub(sub);

		assertThat(found).hasValueSatisfying(i -> assertThat(i.getUser().getId()).isEqualTo(user.getId()));
		assertThat(identities.findByAuth0Sub(passwordSub())).isEmpty();
	}

	@Test
	void findsUserByEmailIgnoringCase() {
		var email = uniqueEmail();
		var user = em.persist(new User(email, "Jane Doe", Instant.now()));
		em.flush();
		em.clear();

		assertThat(users.findAllByEmail(email.toUpperCase()))
			.singleElement()
			.satisfies(u -> assertThat(u.getId()).isEqualTo(user.getId()));
		assertThat(users.findAllByEmail("other-" + email)).isEmpty();
	}

}
