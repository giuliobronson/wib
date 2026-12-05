package io.github.giuliobronson.wib.auth.internal.services;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.giuliobronson.wib.auth.internal.domain.entities.Identity;
import io.github.giuliobronson.wib.auth.internal.domain.entities.User;
import io.github.giuliobronson.wib.auth.internal.domain.exceptions.AmbiguousEmailException;
import io.github.giuliobronson.wib.auth.internal.repositories.IdentityRepository;
import io.github.giuliobronson.wib.auth.internal.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

/**
 * Resolves the wib user for a verified identity: returning login, first login or linking by
 * email (design D6). Everything runs in one transaction, so any error undoes what was written.
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository users;

	private final IdentityRepository identities;

	/**
	 * Must only be called with identities whose email is verified; the caller performs that
	 * check.
	 *
	 * @throws AmbiguousEmailException if the identity is new and more than one user has its email
	 */
	@Transactional
	public User recordLogin(String auth0Sub, String email, String name) {
		var now = Instant.now();

		var existing = identities.findByAuth0Sub(auth0Sub);
		if (existing.isPresent()) {
			var identity = existing.get();
			identity.recordLogin(email, now);
			var user = identity.getUser();
			user.recordLogin(email, name, now);
			return user;
		}

		var candidates = users.findAllByEmail(email);
		var user = switch (candidates.size()) {
			case 0 -> users.save(new User(email, name, now));
			case 1 -> {
				var u = candidates.getFirst();
				u.recordLogin(email, name, now);
				yield u;
			}
			default -> throw new AmbiguousEmailException(candidates.size(), auth0Sub);
		};
		identities.save(new Identity(user, auth0Sub, email, now));
		return user;
	}

}
