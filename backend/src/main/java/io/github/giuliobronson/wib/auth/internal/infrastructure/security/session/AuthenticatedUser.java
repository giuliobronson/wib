package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

/**
 * The wib principal stored in the session. It implements {@link OidcUser} only because
 * {@code oauth2Login} requires it; it carries no ID token, no user info and no provider
 * {@code sub}, so that no Auth0 data is serialized into the session (design D2/D5).
 */
public record AuthenticatedUser(UUID id, String email, String name) implements OidcUser, Serializable {

	/** The internal identifier; becomes the session's {@code PRINCIPAL_NAME}. */
	@Override
	public String getName() {
		return id.toString();
	}

	@Override
	public Map<String, Object> getClaims() {
		var claims = new HashMap<String, Object>();
		claims.put(StandardClaimNames.EMAIL, email);
		if (name != null) {
			claims.put(StandardClaimNames.NAME, name);
		}
		return claims;
	}

	@Override
	public Map<String, Object> getAttributes() {
		return getClaims();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of();
	}

	/** Always {@code null}: the ID token is discarded after login. */
	@Override
	public OidcIdToken getIdToken() {
		return null;
	}

	/** Always {@code null}: the user info data is already in {@link #email()} and {@link #name()}. */
	@Override
	public OidcUserInfo getUserInfo() {
		return null;
	}

}
