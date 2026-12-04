package io.github.giuliobronson.wib.auth.internal;

import static io.github.giuliobronson.wib.auth.internal.Logins.googleSub;
import static io.github.giuliobronson.wib.auth.internal.Logins.identity;
import static io.github.giuliobronson.wib.auth.internal.Logins.login;
import static io.github.giuliobronson.wib.auth.internal.Logins.passwordSub;
import static io.github.giuliobronson.wib.auth.internal.Logins.uniqueEmail;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

/**
 * Success and unverified-email scenarios of the spec requirements "Cadastro no primeiro acesso",
 * "E-mail verificado obrigatório" and "Conta única por pessoa". Each test runs in a transaction
 * that is rolled back at the end; failure scenarios with a real rollback live in
 * {@link LinkingFailureTests}.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UserRegistry.class)
class LoginRegistrationTests {

	@Autowired
	UserRegistry registry;

	@Autowired
	UserRepository users;

	@Autowired
	IdentityRepository identities;

	@Autowired
	TestEntityManager em;

	@Test
	void firstLogin() {
		var email = uniqueEmail();
		var sub = googleSub();

		var principal = (AuthenticatedUser) login(registry, identity(sub, email, true, "Jane Doe"));

		var user = users.findById(principal.id()).orElseThrow();
		assertThat(user.getEmail()).isEqualTo(email);
		assertThat(user.getName()).isEqualTo("Jane Doe");
		assertThat(identities.findByAuth0Sub(sub))
			.hasValueSatisfying(i -> assertThat(i.getUser().getId()).isEqualTo(principal.id()));

		// The principal carries no tokens and no provider identifier.
		assertThat(principal.getIdToken()).isNull();
		assertThat(principal.getUserInfo()).isNull();
		assertThat(principal.getClaims()).doesNotContainKey("sub").doesNotContainValue(sub);
		assertThat(principal.getName()).isEqualTo(principal.id().toString());
	}

	@Test
	void returningLogin() {
		var sub = passwordSub();
		var first = (AuthenticatedUser) login(registry, identity(sub, uniqueEmail(), true, "Jane Doe"));
		em.flush();
		em.clear();

		var newEmail = uniqueEmail();
		var returning = (AuthenticatedUser) login(registry, identity(sub, newEmail, true, "Jane A. Doe"));
		em.flush();
		em.clear();

		assertThat(returning.id()).isEqualTo(first.id());
		var user = users.findById(first.id()).orElseThrow();
		assertThat(user.getEmail()).isEqualTo(newEmail);
		assertThat(user.getName()).isEqualTo("Jane A. Doe");
		assertThat(user.getLastLoginAt()).isAfterOrEqualTo(user.getCreatedAt());
		assertThat(identities.findByAuth0Sub(sub).orElseThrow().getEmail()).isEqualTo(newEmail);
		assertThat(users.findAllByEmail(newEmail)).hasSize(1);
	}

	@Test
	void unverifiedEmailIsNotRegistered() {
		var email = uniqueEmail();
		var sub = passwordSub();

		assertThatThrownBy(() -> login(registry, identity(sub, email, false, "Jane Doe")))
			.isInstanceOfSatisfying(OAuth2AuthenticationException.class,
					e -> assertThat(e.getError().getErrorCode()).isEqualTo(LoginError.EMAIL_NOT_VERIFIED.code()));

		assertThat(users.findAllByEmail(email)).isEmpty();
		assertThat(identities.findByAuth0Sub(sub)).isEmpty();
	}

	@Test
	void secondSignInMethodWithSameEmail() {
		var email = uniqueEmail();
		var google = (AuthenticatedUser) login(registry, identity(googleSub(), email, true, "Jane Doe"));
		em.flush();

		var passwordSub = passwordSub();
		var password = (AuthenticatedUser) login(registry, identity(passwordSub, email.toUpperCase(), true, "Jane Doe"));
		em.flush();
		em.clear();

		assertThat(password.id()).isEqualTo(google.id());
		assertThat(users.findAllByEmail(email)).hasSize(1);
		assertThat(identities.findByAuth0Sub(passwordSub).orElseThrow().getUser().getId()).isEqualTo(google.id());
	}

	@Test
	void reverseOrder() {
		var email = uniqueEmail();
		var password = (AuthenticatedUser) login(registry, identity(passwordSub(), email, true, "Jane Doe"));
		em.flush();

		var googleSub = googleSub();
		var google = (AuthenticatedUser) login(registry, identity(googleSub, email, true, "Jane Doe"));
		em.flush();
		em.clear();

		assertThat(google.id()).isEqualTo(password.id());
		assertThat(users.findAllByEmail(email)).hasSize(1);
		assertThat(identities.findByAuth0Sub(googleSub).orElseThrow().getUser().getId()).isEqualTo(password.id());
	}

	@Test
	void sameEmailWithoutVerificationIsNotLinked() {
		var email = uniqueEmail();
		var existing = (AuthenticatedUser) login(registry, identity(googleSub(), email, true, "Jane Doe"));
		em.flush();

		var intruderSub = passwordSub();
		assertThatThrownBy(() -> login(registry, identity(intruderSub, email, false, "Intruder")))
			.isInstanceOfSatisfying(OAuth2AuthenticationException.class,
					e -> assertThat(e.getError().getErrorCode()).isEqualTo(LoginError.EMAIL_NOT_VERIFIED.code()));
		em.clear();

		assertThat(identities.findByAuth0Sub(intruderSub)).isEmpty();
		assertThat(users.findAllByEmail(email)).singleElement()
			.satisfies(u -> {
				assertThat(u.getId()).isEqualTo(existing.id());
				assertThat(u.getName()).isEqualTo("Jane Doe");
			});
	}

}
