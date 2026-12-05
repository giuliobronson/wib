package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * Sends every failed login back to the SPA as {@code /?error=<code>} (design D4): provider
 * errors, cancelled logins and the errors raised by {@link WibOidcUserService}.
 */
@Slf4j
public class LoginFailureHandler implements AuthenticationFailureHandler {

	private final RedirectStrategy redirect = new DefaultRedirectStrategy();

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException {
		var error = LoginError.from(exception);
		log.info("Login failed ({}): {}", error.code(), exception.getMessage());
		redirect.sendRedirect(request, response, "/?error=" + error.code());
	}

}
