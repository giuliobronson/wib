package io.github.giuliobronson.wib.auth.internal;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Starts the login at {@code GET /api/auth/login} itself (design D3), without the
 * {@code /{registrationId}} suffix Spring expects: wib has a single provider, so the SPA's
 * "Entrar" link does not need to know its registration id.
 */
class LoginAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

	private final RequestMatcher loginRequest = pathPattern(HttpMethod.GET, SecurityConfig.LOGIN_URI);

	private final DefaultOAuth2AuthorizationRequestResolver delegate;

	LoginAuthorizationRequestResolver(ClientRegistrationRepository clients) {
		this.delegate = new DefaultOAuth2AuthorizationRequestResolver(clients, SecurityConfig.LOGIN_URI);
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
		return loginRequest.matches(request) ? delegate.resolve(request, SecurityConfig.REGISTRATION_ID) : null;
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
		return delegate.resolve(request, clientRegistrationId);
	}

}
