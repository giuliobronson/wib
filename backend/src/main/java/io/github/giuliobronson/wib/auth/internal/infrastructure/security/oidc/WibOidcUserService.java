package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import io.github.giuliobronson.wib.auth.internal.domain.entities.User;
import io.github.giuliobronson.wib.auth.internal.domain.exceptions.AmbiguousEmailException;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.session.AuthenticatedUser;
import io.github.giuliobronson.wib.auth.internal.services.UserService;
import lombok.extern.slf4j.Slf4j;

/**
 * Called by {@code oauth2Login} after Spring validates the ID token (design D5). Refuses
 * unverified emails, registers or links the user and returns the wib principal in place of
 * the provider's {@link OidcUser}.
 */
@Component
@Slf4j
public class WibOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

	private final OAuth2UserService<OidcUserRequest, OidcUser> provider;

	private final UserService userService;

	@Autowired
	public WibOidcUserService(UserService userService) {
		this(new OidcUserService(), userService);
	}

	WibOidcUserService(OAuth2UserService<OidcUserRequest, OidcUser> provider, UserService userService) {
		this.provider = provider;
		this.userService = userService;
	}

	@Override
	public OidcUser loadUser(OidcUserRequest request) {
		var oidcUser = provider.loadUser(request);

		if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
			throw LoginError.EMAIL_NOT_VERIFIED.exception();
		}
		if (!StringUtils.hasText(oidcUser.getEmail())) {
			log.error("Login refused: identity {} has no email", oidcUser.getSubject());
			throw LoginError.LOGIN_FAILED.exception();
		}

		try {
			return principal(userService.recordLogin(oidcUser.getSubject(), oidcUser.getEmail(), oidcUser.getFullName()));
		}
		catch (AmbiguousEmailException e) {
			log.error("Login refused: {}", e.getMessage());
			throw LoginError.LOGIN_FAILED.exception(e);
		}
		catch (RuntimeException e) {
			log.error("Login refused: failed to register or link identity {}", oidcUser.getSubject(), e);
			throw LoginError.LOGIN_FAILED.exception(e);
		}
	}

	private static AuthenticatedUser principal(User user) {
		return new AuthenticatedUser(user.getId(), user.getEmail(), user.getName());
	}

}
