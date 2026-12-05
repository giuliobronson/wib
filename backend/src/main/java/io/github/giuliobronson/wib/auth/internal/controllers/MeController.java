package io.github.giuliobronson.wib.auth.internal.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.giuliobronson.wib.auth.CurrentUser;
import lombok.RequiredArgsConstructor;

/** {@code GET /api/me}: the user of the session, without the provider's identifier. */
@RestController
@RequiredArgsConstructor
class MeController {

	private final CurrentUser currentUser;

	@GetMapping("/me")
	Me me() {
		return new Me(currentUser.id(), currentUser.email(), currentUser.name());
	}

	record Me(UUID id, String email, String name) {
	}

}
