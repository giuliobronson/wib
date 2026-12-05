package io.github.giuliobronson.wib.auth.internal.infrastructure.security;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;

import io.github.giuliobronson.wib.auth.internal.infrastructure.security.session.AuthenticatedUser;
import jakarta.servlet.http.Cookie;

/**
 * Creates sessions in {@code spring_session} as a completed login would leave them, and lets
 * tests move their timestamps to the past.
 */
@TestComponent
public class TestSessions {

	private final SessionRepository<? extends Session> sessions;

	private final JdbcTemplate jdbc;

	private final List<String> created = new ArrayList<>();

	TestSessions(SessionRepository<? extends Session> sessions, JdbcTemplate jdbc) {
		this.sessions = sessions;
		this.jdbc = jdbc;
	}

	public static AuthenticatedUser user() {
		return new AuthenticatedUser(UUID.randomUUID(), "jane." + UUID.randomUUID() + "@example.com", "Jane Doe");
	}

	/** An authenticated session for {@code user}; returns its id. */
	public String authenticated(AuthenticatedUser user) {
		var authentication = new OAuth2AuthenticationToken(user, user.getAuthorities(), "auth0");
		var id = save(sessions, new SecurityContextImpl(authentication));
		created.add(id);
		return id;
	}

	private static <S extends Session> String save(SessionRepository<S> repository, SecurityContext context) {
		var session = repository.createSession();
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
		repository.save(session);
		return session.getId();
	}

	/** The {@code SESSION} cookie as Spring Session writes it (Base64 of the id). */
	public static Cookie cookie(String sessionId) {
		return new Cookie("SESSION", Base64.getEncoder().encodeToString(sessionId.getBytes()));
	}

	public void setCreationTime(String sessionId, Instant creationTime) {
		jdbc.update("update spring_session set creation_time = ? where session_id = ?", creationTime.toEpochMilli(),
				sessionId);
	}

	/** Moves the last access to {@code lastAccess}, keeping {@code expiry_time} consistent with it. */
	public void setLastAccessTime(String sessionId, Instant lastAccess) {
		jdbc.update("""
				update spring_session
				set last_access_time = ?, expiry_time = ? + max_inactive_interval * 1000
				where session_id = ?""", lastAccess.toEpochMilli(), lastAccess.toEpochMilli(), sessionId);
	}

	public boolean exists(String sessionId) {
		return sessions.findById(sessionId) != null;
	}

	public void deleteCreated() {
		created.forEach(sessions::deleteById);
		created.clear();
	}

}
