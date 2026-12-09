package io.github.giuliobronson.wib;

import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Points the test context at a throwaway PostgreSQL in Docker, the same image as
 * {@code compose.yaml}, in place of the database from {@code .env}. Flyway and
 * {@code ddl-auto=validate} run against it as in production.
 * <p>
 * The container is started once per JVM and shared by every test context. It is not a bean, so
 * Spring never stops it when a context closes; Testcontainers removes it when the JVM exits.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestPostgres {

	private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

	static {
		POSTGRES.start();
	}

	@Bean
	JdbcConnectionDetails testPostgresConnectionDetails() {
		return new JdbcConnectionDetails() {

			@Override
			public String getUsername() {
				return POSTGRES.getUsername();
			}

			@Override
			public String getPassword() {
				return POSTGRES.getPassword();
			}

			@Override
			public String getJdbcUrl() {
				return POSTGRES.getJdbcUrl();
			}

		};
	}

}
