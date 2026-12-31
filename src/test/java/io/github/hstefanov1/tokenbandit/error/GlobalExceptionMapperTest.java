package io.github.hstefanov1.tokenbandit.error;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class GlobalExceptionMapperTest {

    @Test
    void handleProvider_ShouldReturn502() {
        given().when().get("/test/errors/provider")
            .then().statusCode(502)
            .body("message", equalTo("The LLM provider failed to process the request"))
            .body("detail", equalTo("Provider unavailable"));
    }

    @Test
    void handleWeb_ShouldReturn405() {
        // POST on a GET-only endpoint raises a 405
        given().when().post("/test/errors/provider")
            .then().statusCode(405)
            .body("message", equalTo("Method Not Allowed"));
    }

    @Test
    void handleAny_ShouldReturn500() {
        given().when().get("/test/errors/unexpected")
            .then().statusCode(500)
            .body("message", equalTo("Oops, something went wrong!"))
            .body("detail", equalTo("Internal error"));
    }
}
