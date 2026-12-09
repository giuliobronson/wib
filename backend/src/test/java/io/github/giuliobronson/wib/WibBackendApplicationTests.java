package io.github.giuliobronson.wib;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import io.github.giuliobronson.wib.auth.internal.infrastructure.security.TestAuth0;

@SpringBootTest
@Import({ TestPostgres.class, TestAuth0.class })
class WibBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
