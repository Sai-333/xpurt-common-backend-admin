package com.xpurt.integration.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Helper utility for making REST API calls in tests.
 */
@Component
public class ApiTestHelper {

    private final ObjectMapper objectMapper;
    private String baseUrl;

    @Value("${integration.test.base-url:http://localhost:8080}")
    private String defaultBaseUrl;

    @Autowired
    public ApiTestHelper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    private String getBaseUrl() {
        return baseUrl != null ? baseUrl : defaultBaseUrl;
    }

    public RequestSpecification given() {
        return RestAssured.given()
                .baseUri(getBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    public RequestSpecification given(String authToken) {
        return given().header("Authorization", "Bearer " + authToken);
    }

    public Response post(String path, Object body) {
        return given()
                .body(body)
                .post(path);
    }

    public Response post(String path, Object body, String authToken) {
        return given(authToken)
                .body(body)
                .post(path);
    }

    public Response get(String path) {
        return given().get(path);
    }

    public Response get(String path, String authToken) {
        return given(authToken).get(path);
    }

    public Response get(String path, Map<String, Object> queryParams, String authToken) {
        RequestSpecification spec = given(authToken);
        queryParams.forEach(spec::queryParam);
        return spec.get(path);
    }

    public Response put(String path, Object body, String authToken) {
        return given(authToken)
                .body(body)
                .put(path);
    }

    public Response patch(String path, Object body, String authToken) {
        return given(authToken)
                .body(body)
                .patch(path);
    }

    public Response delete(String path, String authToken) {
        return given(authToken).delete(path);
    }

    public <T> T extractData(Response response, Class<T> clazz) {
        return response.then()
                .extract()
                .jsonPath()
                .get("data");
    }

    public String extractToken(Response response) {
        return response.then()
                .extract()
                .jsonPath()
                .getString("data.accessToken");
    }
}

