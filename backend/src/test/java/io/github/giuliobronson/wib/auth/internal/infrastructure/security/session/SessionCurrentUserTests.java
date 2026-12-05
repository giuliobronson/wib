package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

import io.github.giuliobronson.wib.auth.CurrentUser;

class SessionCurrentUserTests {

	CurrentUser currentUser = new SessionCurrentUser();

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void exposesTheSessionUser() {
		var principal = new AuthenticatedUser(UUID.randomUUID(), "jane@example.com", "Jane Doe");
		SecurityContextHolder.getContext()
			.setAuthentication(new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "auth0"));

		assertThat(currentUser.id()).isEqualTo(principal.id());
		assertThat(currentUser.email()).isEqualTo("jane@example.com");
		assertThat(currentUser.name()).isEqualTo("Jane Doe");
	}

	@Test
	void failsWithoutAuthenticatedUser() {
		assertThatThrownBy(currentUser::id).isInstanceOf(IllegalStateException.class);
	}

}
