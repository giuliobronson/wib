package io.github.giuliobronson.wib.auth.internal.infrastructure.security;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.Auth0LogoutSuccessHandler;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.DiscardingAuthorizedClientRepository;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.LoginAuthorizationRequestResolver;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.LoginFailureHandler;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.oidc.WibOidcUserService;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.session.SessionLifetimeProperties;
import io.github.giuliobronson.wib.auth.internal.infrastructure.security.session.SessionMaxLifetimeFilter;

/**
 * HTTP security of wib (design D2, D3, D4 and D7): the backend drives the whole login (BFF),
 * the session is the proof of identity, {@code /api/**} answers {@code 401} instead of
 * redirecting, and the SPA's static files are public.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SessionLifetimeProperties.class)
class SecurityConfig {

	/** The Auth0 client registration, as in {@code spring.security.oauth2.client.registration.auth0}. */
	private static final String REGISTRATION_ID = "auth0";

	private static final String LOGIN_URI = "/api/auth/login";

	/** Must match {@code spring.security.oauth2.client.registration.auth0.redirect-uri}. */
	private static final String CALLBACK_URI = "/api/auth/callback/*";

	private static final String LOGOUT_URI = "/api/auth/logout";

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, WibOidcUserService oidcUserService,
			ClientRegistrationRepository clients, SessionLifetimeProperties session) throws Exception {
		http.authorizeHttpRequests(requests -> requests
				.requestMatchers("/api/auth/**").permitAll()
				.requestMatchers("/api/**").authenticated()
				// The SPA (index.html and its assets) is public; it calls /api/me to find out who is logged in.
				.anyRequest().permitAll())
			.exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
					new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), pathPattern("/api/**")))
			// After login the user always lands on "/"; saving the rejected request would only create
			// a session for every anonymous call to /api/**.
			.requestCache(RequestCacheConfigurer::disable)
			.oauth2Login(login -> login
				// A custom login page also stops Spring from generating its own at /login.
				.loginPage(LOGIN_URI)
				.authorizationEndpoint(authorization -> authorization
					.authorizationRequestResolver(new LoginAuthorizationRequestResolver(clients, LOGIN_URI, REGISTRATION_ID)))
				.redirectionEndpoint(redirection -> redirection.baseUri(CALLBACK_URI))
				.userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService))
				.authorizedClientRepository(new DiscardingAuthorizedClientRepository())
				.defaultSuccessUrl("/", true)
				.failureHandler(new LoginFailureHandler()))
			.logout(logout -> logout
				.logoutUrl(LOGOUT_URI)
				.logoutSuccessHandler(new Auth0LogoutSuccessHandler(clients, REGISTRATION_ID)))
			.csrf(csrf -> csrf
				.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
				.csrfTokenRequestHandler(csrfTokenRequestHandler()))
			// Runs before the security context is loaded, so an expired session is never authenticated.
			.addFilterBefore(new SessionMaxLifetimeFilter(session.maxLifetime()), SecurityContextHolderFilter.class);
		return http.build();
	}

	/**
	 * Accepts the raw token of the {@code XSRF-TOKEN} cookie both in the {@code X-XSRF-TOKEN}
	 * header (sent by {@code fetch}) and in the {@code _csrf} field (sent by the logout form).
	 * <p>
	 * {@code csrf.spa()} is not used because it expects a XOR-masked token in the {@code _csrf}
	 * field, which a SPA reading the cookie cannot provide. Masking only protects tokens rendered
	 * in response bodies (BREACH); here the token only travels in the cookie.
	 * <p>
	 * A {@code null} attribute name loads the token on every request, so the {@code XSRF-TOKEN}
	 * cookie is issued even before the SPA makes its first state-changing request.
	 */
	private static CsrfTokenRequestAttributeHandler csrfTokenRequestHandler() {
		var handler = new CsrfTokenRequestAttributeHandler();
		handler.setCsrfRequestAttributeName(null);
		return handler;
	}

}
