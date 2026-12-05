package io.github.giuliobronson.wib.auth.internal.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.giuliobronson.wib.auth.internal.domain.entities.User;

public interface UserRepository extends JpaRepository<User, UUID> {

	/**
	 * Case-insensitive lookup using {@code lower(email)}, so that it hits the
	 * {@code users_lower_email_idx} index (the derived {@code IgnoreCase} uses {@code upper}).
	 */
	@Query("select u from User u where lower(u.email) = lower(:email)")
	List<User> findAllByEmail(@Param("email") String email);

}
