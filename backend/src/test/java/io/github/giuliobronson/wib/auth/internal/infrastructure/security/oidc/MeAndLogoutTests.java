package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

/** Spec requirements "Consulta do usuário atual" and "Logout" (design D3). */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestPostgres.class, TestAuth0.class, TestSessions.class })
class MeAndLogoutTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	TestSessions sessions;

	@AfterEach
	void deleteSessions() {
		sessions.deleteCreated();
	}

	@Test
	void meReturnsTheSessionUserWithoutProviderIdentifier() throws Exception {
		var user = TestSessions.user();

		mvc.perform(get("/api/me").with(oidcLogin().oidcUser(user)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(user.id().toString()))
			.andExpect(jsonPath("$.email").value(user.email()))
			.andExpect(jsonPath("$.name").value("Jane Doe"))
			.andExpect(jsonPath("$.sub").doesNotExist())
			.andExpect(jsonPath("$.length()").value(3));
	}

	@Test
	void logoutEndsTheSessionAndRedirectsToProviderLogout() throws Exception {
		var id = sessions.authenticated(TestSessions.user());
		var session = TestSessions.cookie(id);
		mvc.perform(get("/api/me").cookie(session)).andExpect(status().isOk());

		mvc.perform(post("/api/auth/logout").cookie(session).with(csrf()))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl(TestAuth0.END_SESSION_ENDPOINT + "?client_id=" + TestAuth0.CLIENT_ID
					+ "&post_logout_redirect_uri=http://localhost/"));

		assertThat(sessions.exists(id)).isFalse();
		mvc.perform(get("/api/me").cookie(session)).andExpect(status().isUnauthorized());
	}

}
