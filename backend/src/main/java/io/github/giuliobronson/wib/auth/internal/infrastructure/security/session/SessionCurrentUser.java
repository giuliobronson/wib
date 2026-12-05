package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import io.github.giuliobronson.wib.auth.CurrentUser;

/** Reads the {@link AuthenticatedUser} from the security context on every call. */
@Component
class SessionCurrentUser implements CurrentUser {

	@Override
	public UUID id() {
		return principal().id();
	}

	@Override
	public String email() {
		return principal().email();
	}

	@Override
	public String name() {
		return principal().name();
	}

	private static AuthenticatedUser principal() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
			return user;
		}
		throw new IllegalStateException("No authenticated user in the current request");
	}

}
