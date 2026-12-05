package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Invalidates sessions older than the maximum lifetime (design D2). Spring Session only expires
 * sessions by inactivity, so a session in continuous use would otherwise live forever.
 */
public class SessionMaxLifetimeFilter extends OncePerRequestFilter {

	private final Duration maxLifetime;

	public SessionMaxLifetimeFilter(Duration maxLifetime) {
		this.maxLifetime = maxLifetime;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		var session = request.getSession(false);
		if (session != null) {
			var expiresAt = Instant.ofEpochMilli(session.getCreationTime()).plus(maxLifetime);
			if (!Instant.now().isBefore(expiresAt)) {
				session.invalidate();
			}
		}
		chain.doFilter(request, response);
	}

}
