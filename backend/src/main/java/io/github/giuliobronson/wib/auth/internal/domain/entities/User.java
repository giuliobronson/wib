package io.github.giuliobronson.wib.auth.internal.domain.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A wib user. {@code id} is the internal identifier, independent of the provider; domain
 * tables reference {@code users.id}, never the Auth0 {@code sub}.
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	private String email;

	private String name;

	private Instant createdAt;

	private Instant lastLoginAt;

	public User(String email, String name, Instant now) {
		this.email = email;
		this.name = name;
		this.createdAt = now;
		this.lastLoginAt = now;
	}

	public void recordLogin(String email, String name, Instant now) {
		this.email = email;
		this.name = name;
		this.lastLoginAt = now;
	}

}
