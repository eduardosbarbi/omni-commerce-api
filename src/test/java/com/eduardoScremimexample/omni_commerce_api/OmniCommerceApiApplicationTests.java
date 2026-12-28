package com.eduardoScremimexample.omni_commerce_api;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.security.jwt.secret=test-only-signing-secret-at-least-32-bytes-long")
class OmniCommerceApiApplicationTests {

	@Test
	void contextLoads() {
	}

}

