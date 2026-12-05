package io.github.giuliobronson.wib.auth.internal.domain.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One sign-in method (Auth0 connection) of a {@link User}, identified by its {@code sub}.
 */
@Entity
@Table(name = "identities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Identity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	private String auth0Sub;

	private String email;

	private Instant createdAt;

	private Instant lastLoginAt;

	public Identity(User user, String auth0Sub, String email, Instant now) {
		this.user = user;
		this.auth0Sub = auth0Sub;
		this.email = email;
		this.createdAt = now;
		this.lastLoginAt = now;
	}

	public void recordLogin(String email, Instant now) {
		this.email = email;
		this.lastLoginAt = now;
	}

}
