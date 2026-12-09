package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;

import io.github.giuliobronson.wib.TestPostgres;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestAuth0;

/**
 * Spec scenario "Cookie após login": flags of the {@code SESSION} cookie (design D2).
 * <p>
 * Runs against the embedded Tomcat, not MockMvc: Spring Boot only applies
 * {@code server.servlet.session.cookie.*} to Spring Session's cookie when there is an embedded
 * web server.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import({ TestPostgres.class, TestAuth0.class })
class SessionCookieTests {

	@LocalServerPort
	int port;

	@Test
	void sessionCookieIsHttpOnlySecureAndLax() throws Exception {
		// Starting the login is the first request that creates a session.
		var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/auth/login")).build();
		try (var client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build()) {
			var response = client.send(request, HttpResponse.BodyHandlers.discarding());

			assertThat(response.statusCode()).isEqualTo(302);
			assertThat(response.headers().allValues(HttpHeaders.SET_COOKIE)).filteredOn(c -> c.startsWith("SESSION="))
				.singleElement()
				.satisfies(c -> assertThat(c).contains("Path=/", "HttpOnly", "Secure", "SameSite=Lax"));
		}
	}

}
