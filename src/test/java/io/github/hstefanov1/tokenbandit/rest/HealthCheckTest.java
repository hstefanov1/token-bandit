package io.github.hstefanov1.tokenbandit.rest;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class HealthCheckTest {

    @Test
    void getLivenessAndReadiness_ShouldReturn200() {
        given()
            .when()
            .get("/q/health")
            .then()
            .statusCode(200)
            .body("status", equalTo("UP"));
    }
}
