package io.github.giuliobronson.wib.auth.internal;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface IdentityRepository extends JpaRepository<Identity, UUID> {

	Optional<Identity> findByAuth0Sub(String auth0Sub);

}
