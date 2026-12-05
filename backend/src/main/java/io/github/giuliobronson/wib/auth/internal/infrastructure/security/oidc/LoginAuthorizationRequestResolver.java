package io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Starts the login at the login URI itself (design D3), without the
 * {@code /{registrationId}} suffix Spring expects: wib has a single provider, so the SPA's
 * "Entrar" link does not need to know its registration id.
 */
public class LoginAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

	private final RequestMatcher loginRequest;

	private final String registrationId;

	private final DefaultOAuth2AuthorizationRequestResolver delegate;

	/**
	 * @param loginUri the route that starts the login, e.g. {@code /api/auth/login}
	 * @param registrationId the client registration the login goes to
	 */
	public LoginAuthorizationRequestResolver(ClientRegistrationRepository clients, String loginUri,
			String registrationId) {
		this.loginRequest = pathPattern(HttpMethod.GET, loginUri);
		this.registrationId = registrationId;
		this.delegate = new DefaultOAuth2AuthorizationRequestResolver(clients, loginUri);
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
		return loginRequest.matches(request) ? delegate.resolve(request, registrationId) : null;
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
		return delegate.resolve(request, clientRegistrationId);
	}

}
