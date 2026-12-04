package io.github.giuliobronson.wib.auth.internal;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Resolves the wib user for a verified identity: returning login, first login or linking by
 * email (design D6). Everything runs in one transaction, so any error undoes what was written.
 */
@Service
@RequiredArgsConstructor
@Slf4j
class UserRegistry {

	private final UserRepository users;

	private final IdentityRepository identities;

	/**
	 * Must only be called with identities whose email is verified; {@link WibOidcUserService}
	 * performs that check.
	 */
	@Transactional
	AuthenticatedUser recordLogin(String auth0Sub, String email, String name) {
		var now = Instant.now();

		var existing = identities.findByAuth0Sub(auth0Sub);
		if (existing.isPresent()) {
			var identity = existing.get();
			identity.recordLogin(email, now);
			var user = identity.getUser();
			user.recordLogin(email, name, now);
			return principal(user);
		}

		var candidates = users.findAllByEmail(email);
		var user = switch (candidates.size()) {
			case 0 -> users.save(new User(email, name, now));
			case 1 -> {
				var u = candidates.getFirst();
				u.recordLogin(email, name, now);
				yield u;
			}
			default -> {
				log.error("Login refused: {} users share the same email; cannot choose which one to link identity {} to",
						candidates.size(), auth0Sub);
				throw LoginError.LOGIN_FAILED.exception();
			}
		};
		identities.save(new Identity(user, auth0Sub, email, now));
		return principal(user);
	}

	private static AuthenticatedUser principal(User user) {
		return new AuthenticatedUser(user.getId(), user.getEmail(), user.getName());
	}

}
