package com.project.springAIClient;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {
    // Base class for all integration tests with Spring Boot test configuration
    // Uses test profile to load test-specific application configuration
}
