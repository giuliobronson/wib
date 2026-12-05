package io.github.giuliobronson.wib.auth.internal.infrastructure.security.session;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Maximum lifetime of a session, however active it is (design D2). The inactivity timeout is
 * Spring Session's own {@code spring.session.timeout}.
 *
 * @param maxLifetime time after the session's creation at which it is invalidated
 */
@ConfigurationProperties("wib.session")
public record SessionLifetimeProperties(@DefaultValue("24h") Duration maxLifetime) {
}
