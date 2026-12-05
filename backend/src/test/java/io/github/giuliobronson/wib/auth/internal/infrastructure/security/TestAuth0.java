package io.github.giuliobronson.wib.auth.internal.infrastructure.security;

import java.util.Map;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Auth0LogoutSuccessHandler;

/**
 * Replaces the Auth0 registration from {@code .env} with a fixed one, so that web tests neither
 * reach Auth0 (OIDC discovery) nor depend on the tenant's URLs.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestAuth0 {

	public static final String ISSUER = "https://wib-test.example.com";

	public static final String CLIENT_ID = "test-client-id";

	public static final String END_SESSION_ENDPOINT = ISSUER + "/oidc/logout";

	@Bean
	ClientRegistrationRepository clientRegistrationRepository() {
		return new InMemoryClientRegistrationRepository(ClientRegistration.withRegistrationId("auth0")
			.clientId(CLIENT_ID)
			.clientSecret("test-client-secret")
			.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
			.redirectUri("{baseUrl}/api/auth/callback/{registrationId}")
			.scope("openid", "profile", "email")
			.issuerUri(ISSUER + "/")
			.authorizationUri(ISSUER + "/authorize")
			.tokenUri(ISSUER + "/oauth/token")
			.jwkSetUri(ISSUER + "/.well-known/jwks.json")
			.userInfoUri(ISSUER + "/userinfo")
			.userNameAttributeName("sub")
			.providerConfigurationMetadata(
					Map.of(Auth0LogoutSuccessHandler.END_SESSION_ENDPOINT, END_SESSION_ENDPOINT))
			.build());
	}

}
