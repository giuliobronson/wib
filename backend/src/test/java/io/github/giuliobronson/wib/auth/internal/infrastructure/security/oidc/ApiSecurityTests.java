package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.giuliobronson.wib.TestPostgres;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestAuth0;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestSessions;

/**
 * Spec requirements "API protegida" and "Entrada via provedor de identidade": routes, the
 * {@code 401} entry point and the login redirects (design D3, D4).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestPostgres.class, TestAuth0.class, TestSessions.class })
class ApiSecurityTests {

	@Autowired
	MockMvc mvc;

	@Test
	void meWithoutSessionIs401WithoutRedirect() throws Exception {
		mvc.perform(get("/api/me"))
			.andExpect(status().isUnauthorized())
			.andExpect(header().doesNotExist(HttpHeaders.LOCATION));
	}

	@Test
	void anyOtherApiRouteRequiresSession() throws Exception {
		mvc.perform(get("/api/anything")).andExpect(status().isUnauthorized());
	}

	@Test
	void spaFilesArePublic() throws Exception {
		var status = mvc.perform(get("/index.html")).andReturn().getResponse().getStatus();

		// No index.html is built into the test classpath: 404 is fine, 401 or a redirect is not.
		assertThat(status).isNotIn(401, 302);
	}

	@Test
	void loginRedirectsToProvider() throws Exception {
		var location = mvc.perform(get("/api/auth/login"))
			.andExpect(status().isFound())
			.andReturn()
			.getResponse()
			.getRedirectedUrl();

		assertThat(location).startsWith(TestAuth0.ISSUER + "/authorize?");
		var params = UriComponentsBuilder.fromUriString(location).build().getQueryParams();
		assertThat(params.getFirst("response_type")).isEqualTo("code");
		assertThat(params.getFirst("client_id")).isEqualTo(TestAuth0.CLIENT_ID);
		assertThat(decode(params.getFirst("redirect_uri"))).isEqualTo("http://localhost/api/auth/callback/auth0");
		assertThat(decode(params.getFirst("scope"))).contains("openid", "profile", "email");
		assertThat(params.getFirst("state")).isNotBlank();
		assertThat(params.getFirst("code_challenge")).isNotBlank();
		assertThat(params.getFirst("code_challenge_method")).isEqualTo("S256");
	}

	@Test
	void providerErrorRedirectsToLoginFailed() throws Exception {
		mvc.perform(get("/api/auth/callback/auth0").param("error", "access_denied").param("state", "unknown"))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl("/?error=login-failed"));
	}

	@Test
	void unverifiedEmailRedirectsToItsOwnError() throws Exception {
		var response = new MockHttpServletResponse();

		new LoginFailureHandler().onAuthenticationFailure(new MockHttpServletRequest(), response,
				LoginError.EMAIL_NOT_VERIFIED.exception());

		assertThat(response.getRedirectedUrl()).isEqualTo("/?error=email-not-verified");
	}

	@Test
	void otherOAuth2ErrorsRedirectToLoginFailed() throws Exception {
		var response = new MockHttpServletResponse();

		new LoginFailureHandler().onAuthenticationFailure(new MockHttpServletRequest(), response,
				new OAuth2AuthenticationException("invalid_id_token"));

		assertThat(response.getRedirectedUrl()).isEqualTo("/?error=login-failed");
	}

	private static String decode(String value) {
		return URLDecoder.decode(value, StandardCharsets.UTF_8);
	}

}
