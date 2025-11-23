package com.xpurt.integration;

import com.xpurt.integration.base.BaseIntegrationTest;
import com.xpurt.integration.util.ApiTestHelper;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceApiTest extends BaseIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ApiTestHelper apiHelper;

    @BeforeEach
    void setUp() {
        apiHelper.setBaseUrl("http://localhost:" + port);
    }

    @Test
    void testRegisterCandidate() {
        String email = "alice" + System.currentTimeMillis() + "@example.com";
        Response response = apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "CANDIDATE"
            }
            """.formatted(email));

        assertEquals(201, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("data.accessToken"));
        assertNotNull(response.jsonPath().getString("data.refreshToken"));
        assertEquals(email, response.jsonPath().getString("data.email"));
    }

    @Test
    void testRegisterEmployer() {
        String email = "raj" + System.currentTimeMillis() + "@example.com";
        Response response = apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "EMPLOYER"
            }
            """.formatted(email));

        assertEquals(201, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals("EMPLOYER", response.jsonPath().getString("data.type"));
    }

    @Test
    void testLogin() {
        // First register
        String email = "testuser" + System.currentTimeMillis() + "@example.com";
        apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "CANDIDATE"
            }
            """.formatted(email));

        // Then login
        Response response = apiHelper.post("/auth/login", """
            {
                "email": "%s",
                "password": "SecurePass123!"
            }
            """.formatted(email));

        assertEquals(200, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("data.accessToken"));
    }

    @Test
    void testLoginInvalidCredentials() {
        Response response = apiHelper.post("/auth/login", """
            {
                "email": "nonexistent@example.com",
                "password": "WrongPassword"
            }
            """);

        assertEquals(401, response.getStatusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
    }

    @Test
    void testRefreshToken() {
        // Register and get tokens
        String email = "refreshuser" + System.currentTimeMillis() + "@example.com";
        Response registerResponse = apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "CANDIDATE"
            }
            """.formatted(email));
        
        String refreshToken = registerResponse.jsonPath().getString("data.refreshToken");

        // Refresh token
        Response response = apiHelper.post("/auth/refresh", """
            {
                "refreshToken": "%s"
            }
            """.formatted(refreshToken));

        assertEquals(200, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("data.accessToken"));
        // Refresh token should be rotated
        assertNotEquals(refreshToken, response.jsonPath().getString("data.refreshToken"));
    }

    @Test
    void testGetMe() {
        // Register and get token
        String email = "getme" + System.currentTimeMillis() + "@example.com";
        Response registerResponse = apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "CANDIDATE"
            }
            """.formatted(email));
        
        String token = registerResponse.jsonPath().getString("data.accessToken");

        // Get profile
        Response response = apiHelper.get("/auth/me", token);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(email, response.jsonPath().getString("data.email"));
    }

    @Test
    void testUpdateMe() {
        // Register and get token
        String email = "updateme" + System.currentTimeMillis() + "@example.com";
        Response registerResponse = apiHelper.post("/auth/register", """
            {
                "email": "%s",
                "password": "SecurePass123!",
                "type": "CANDIDATE"
            }
            """.formatted(email));
        
        String token = registerResponse.jsonPath().getString("data.accessToken");

        // Update profile
        Response response = apiHelper.put("/auth/me", token, """
            {
                "phone": "+1234567890"
            }
            """);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals("+1234567890", response.jsonPath().getString("data.phone"));
    }
}

