package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import io.github.giuliobronson.wib.auth.internal.services.UserService;

/** Simulates what the provider returns on login, without calling Auth0. */
public final class Logins {

	private Logins() {
	}

	public static OidcUser identity(String sub, String email, boolean verified, String name) {
		var token = OidcIdToken.withTokenValue("test-id-token")
			.subject(sub)
			.claim("email", email)
			.claim("email_verified", verified)
			.claim("name", name)
			.build();
		return new DefaultOidcUser(List.of(), token);
	}

	/** Performs the login as if the provider had returned {@code identity}. */
	public static OidcUser login(UserService userService, OidcUser identity) {
		return new WibOidcUserService(request -> identity, userService).loadUser(null);
	}

	public static String uniqueEmail() {
		return "test." + UUID.randomUUID() + "@example.com";
	}

	public static String googleSub() {
		return "google-oauth2|" + UUID.randomUUID();
	}

	public static String passwordSub() {
		return "auth0|" + UUID.randomUUID();
	}

}
