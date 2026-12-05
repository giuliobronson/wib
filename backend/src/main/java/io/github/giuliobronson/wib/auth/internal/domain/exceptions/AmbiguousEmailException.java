package io.github.giuliobronson.wib.auth.internal.domain.exceptions;

/**
 * More than one user shares the email of an identity signing in for the first time, so it
 * cannot be decided which of them the identity belongs to (design D6).
 */
public class AmbiguousEmailException extends RuntimeException {

	public AmbiguousEmailException(int candidates, String auth0Sub) {
		super(candidates + " users share the same email; cannot choose which one to link identity " + auth0Sub + " to");
	}

}
