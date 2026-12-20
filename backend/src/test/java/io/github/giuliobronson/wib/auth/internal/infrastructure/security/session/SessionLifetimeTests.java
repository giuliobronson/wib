package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import io.github.giuliobronson.wib.TestPostgres;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestAuth0;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestSessions;

/**
 * Spec requirement "Expiração da sessão" (design D2), against real sessions in
 * {@code spring_session}. Inactivity is 30 min and maximum lifetime 24 h, as in
 * {@code application.properties}. The cookie itself is checked in {@link SessionCookieTests}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestPostgres.class, TestAuth0.class, TestSessions.class })
class SessionLifetimeTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	TestSessions sessions;

	@AfterEach
	void deleteSessions() {
		sessions.deleteCreated();
	}

	@Test
	void activeSessionIsAuthenticated() throws Exception {
		var id = sessions.authenticated(TestSessions.user());

		mvc.perform(get("/api/me").cookie(TestSessions.cookie(id))).andExpect(status().isOk());
	}

	@Test
	void inactivity() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		sessions.setLastAccessTime(id, Instant.now().minus(Duration.ofMinutes(31)));

		mvc.perform(get("/api/me").cookie(TestSessions.cookie(id))).andExpect(status().isUnauthorized());
	}

	@Test
	void stillActiveJustBeforeInactivityTimeout() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		sessions.setLastAccessTime(id, Instant.now().minus(Duration.ofMinutes(29)));

		mvc.perform(get("/api/me").cookie(TestSessions.cookie(id))).andExpect(status().isOk());
	}

	@Test
	void maximumLifetime() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		// In continuous use (accessed a minute ago), but created more than 24 h ago.
		sessions.setCreationTime(id, Instant.now().minus(Duration.ofHours(24).plusMinutes(1)));
		sessions.setLastAccessTime(id, Instant.now().minus(Duration.ofMinutes(1)));

		mvc.perform(get("/api/me").cookie(TestSessions.cookie(id))).andExpect(status().isUnauthorized());
		assertThat(sessions.exists(id)).isFalse();
	}

	@Test
	void stillActiveJustBeforeMaximumLifetime() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		sessions.setCreationTime(id, Instant.now().minus(Duration.ofHours(23)));

		mvc.perform(get("/api/me").cookie(TestSessions.cookie(id))).andExpect(status().isOk());
	}

}
