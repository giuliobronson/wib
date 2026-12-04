package io.github.giuliobronson.wib.auth.internal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import lombok.extern.slf4j.Slf4j;

/**
 * Called by {@code oauth2Login} after Spring validates the ID token (design D5). Refuses
 * unverified emails, registers or links the user and returns the wib principal in place of
 * the provider's {@link OidcUser}.
 */
@Component
@Slf4j
class WibOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

	private final OAuth2UserService<OidcUserRequest, OidcUser> provider;

	private final UserRegistry registry;

	@Autowired
	WibOidcUserService(UserRegistry registry) {
		this(new OidcUserService(), registry);
	}

	WibOidcUserService(OAuth2UserService<OidcUserRequest, OidcUser> provider, UserRegistry registry) {
		this.provider = provider;
		this.registry = registry;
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
			return registry.recordLogin(oidcUser.getSubject(), oidcUser.getEmail(), oidcUser.getFullName());
		}
		catch (OAuth2AuthenticationException e) {
			throw e;
		}
		catch (RuntimeException e) {
			log.error("Login refused: failed to register or link identity {}", oidcUser.getSubject(), e);
			throw LoginError.LOGIN_FAILED.exception(e);
		}
	}

}
