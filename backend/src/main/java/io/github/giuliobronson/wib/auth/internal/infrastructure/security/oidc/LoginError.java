package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

/**
 * Login error codes the SPA turns into a message ({@code /?error=<code>}, design D4). This is
 * the contract with the frontend: adding or renaming a code here must be matched there.
 */
enum LoginError {

	EMAIL_NOT_VERIFIED("email-not-verified"),

	LOGIN_FAILED("login-failed");

	private final String code;

	LoginError(String code) {
		this.code = code;
	}

	String code() {
		return code;
	}

	/**
	 * The code to show for a failed login: the wib error the exception carries, or
	 * {@link #LOGIN_FAILED} for anything else (provider errors, cancelled login).
	 */
	static LoginError from(AuthenticationException exception) {
		if (exception instanceof OAuth2AuthenticationException e) {
			for (var error : values()) {
				if (error.code.equals(e.getError().getErrorCode())) {
					return error;
				}
			}
		}
		return LOGIN_FAILED;
	}

	OAuth2AuthenticationException exception() {
		return new OAuth2AuthenticationException(new OAuth2Error(code));
	}

	OAuth2AuthenticationException exception(Throwable cause) {
		return new OAuth2AuthenticationException(new OAuth2Error(code), cause);
	}

}
