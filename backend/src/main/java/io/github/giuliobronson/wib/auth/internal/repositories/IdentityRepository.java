package io.github.giuliobronson.wib.auth.internal.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.giuliobronson.wib.auth.internal.domain.entities.Identity;

public interface IdentityRepository extends JpaRepository<Identity, UUID> {

	Optional<Identity> findByAuth0Sub(String auth0Sub);

}
