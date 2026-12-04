package io.github.giuliobronson.wib.auth.internal;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.util.UrlUtils;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * After the wib session is invalidated, sends the browser to Auth0's {@code end_session_endpoint}
 * so that the provider session ends too, coming back to wib's home page (design D3).
 * <p>
 * Spring's {@code OidcClientInitiatedLogoutSuccessHandler} is not used: it sends the ID token as
 * {@code id_token_hint}, and wib discards the ID token after login (D2). Auth0 accepts
 * {@code client_id} in its place.
 */
class Auth0LogoutSuccessHandler implements LogoutSuccessHandler {

	static final String END_SESSION_ENDPOINT = "end_session_endpoint";

	private final ClientRegistrationRepository clients;

	private final RedirectStrategy redirect = new DefaultRedirectStrategy();

	Auth0LogoutSuccessHandler(ClientRegistrationRepository clients) {
		this.clients = clients;
	}

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {
		redirect.sendRedirect(request, response, targetUrl(request));
	}

	private String targetUrl(HttpServletRequest request) {
		// Built from the request (forwarded headers included), so it matches the logout URL
		// registered in Auth0 for each environment, e.g. http://localhost:5173/ behind Vite.
		var home = UriComponentsBuilder.fromUriString(UrlUtils.buildFullRequestUrl(request))
			.replacePath(request.getContextPath() + "/")
			.replaceQuery(null)
			.fragment(null)
			.toUriString();

		var registration = clients.findByRegistrationId(SecurityConfig.REGISTRATION_ID);
		var endSession = registration.getProviderDetails().getConfigurationMetadata().get(END_SESSION_ENDPOINT);
		if (endSession == null) {
			return home;
		}
		return UriComponentsBuilder.fromUriString(endSession.toString())
			.queryParam("client_id", registration.getClientId())
			.queryParam("post_logout_redirect_uri", home)
			.encode()
			.toUriString();
	}

}
