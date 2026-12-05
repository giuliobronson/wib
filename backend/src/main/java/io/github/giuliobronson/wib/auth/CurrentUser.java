package io.github.giuliobronson.wib.auth;

import java.util.UUID;

/**
 * The authenticated user of the current request. This is the only dependency other modules
 * should have on {@code auth}: it exposes neither Auth0, OIDC nor Spring Security.
 * <p>
 * The methods throw {@link IllegalStateException} when there is no authenticated user, which
 * should not happen on protected {@code /api/**} routes.
 */
public interface CurrentUser {

	/** wib's internal identifier ({@code users.id}), to be referenced by domain tables. */
	UUID id();

	String email();

	/** May be {@code null} if the provider does not supply a name. */
	String name();

}
