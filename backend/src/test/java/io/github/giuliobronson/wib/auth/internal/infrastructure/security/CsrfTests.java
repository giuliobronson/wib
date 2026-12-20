package io.github.giuliobronson.wib.auth.internal.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import io.github.giuliobronson.wib.TestPostgres;

import jakarta.servlet.http.Cookie;

/**
 * Spec requirement "Proteção contra CSRF" (design D7), using the token the way the SPA does: read
 * from the {@code XSRF-TOKEN} cookie and sent back in the header ({@code fetch}) or in the
 * {@code _csrf} field (logout form). {@code POST /api/auth/logout} is the state-changing request.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestPostgres.class, TestAuth0.class, TestSessions.class })
class CsrfTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	TestSessions sessions;

	@AfterEach
	void deleteSessions() {
		sessions.deleteCreated();
	}

	@Test
	void tokenCookieIsIssuedAndReadableByTheSpa() throws Exception {
		var session = TestSessions.cookie(sessions.authenticated(TestSessions.user()));

		var token = mvc.perform(get("/api/me").cookie(session)).andReturn().getResponse().getCookie("XSRF-TOKEN");

		assertThat(token).isNotNull();
		assertThat(token.getValue()).isNotBlank();
		assertThat(token.isHttpOnly()).isFalse();
	}

	@Test
	void postWithoutTokenIsForbidden() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		var session = TestSessions.cookie(id);

		mvc.perform(post("/api/auth/logout").cookie(session)).andExpect(status().isForbidden());

		// Nothing changed: the session is still valid.
		assertThat(sessions.exists(id)).isTrue();
		mvc.perform(get("/api/me").cookie(session)).andExpect(status().isOk());
	}

	@Test
	void postWithWrongTokenIsForbidden() throws Exception {
		var session = TestSessions.cookie(sessions.authenticated(TestSessions.user()));
		var token = csrfCookie(session);

		mvc.perform(post("/api/auth/logout").cookie(session, token).header("X-XSRF-TOKEN", "not-the-token"))
			.andExpect(status().isForbidden());
	}

	@Test
	void postWithTokenInHeaderIsProcessed() throws Exception {
		var session = TestSessions.cookie(sessions.authenticated(TestSessions.user()));
		var token = csrfCookie(session);

		mvc.perform(post("/api/auth/logout").cookie(session, token).header("X-XSRF-TOKEN", token.getValue()))
			.andExpect(status().isFound());
	}

	@Test
	void postWithTokenInFormFieldIsProcessed() throws Exception {
		var session = TestSessions.cookie(sessions.authenticated(TestSessions.user()));
		var token = csrfCookie(session);

		mvc.perform(post("/api/auth/logout").cookie(session, token).param("_csrf", token.getValue()))
			.andExpect(status().isFound());
	}

	private Cookie csrfCookie(Cookie session) throws Exception {
		return mvc.perform(get("/api/me").cookie(session)).andReturn().getResponse().getCookie("XSRF-TOKEN");
	}

}
