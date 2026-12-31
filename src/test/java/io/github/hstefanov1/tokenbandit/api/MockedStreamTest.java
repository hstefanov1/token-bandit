package io.github.hstefanov1.tokenbandit.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class MockedStreamTest {

    @Test
    void streamMocked_shouldReturnMockedChatResponse() {
        Response response = given()
            .contentType("application/json")
            .accept("text/event-stream")
            .body("""
                {
                    "provider": "MOCKED",
                    "prompt": "Hello World!"
                }
                """)
            .when()
            .post("/api/chat/stream")
            .then()
            .statusCode(200)
            .extract()
            .response();

        String expected = """
            data:{"type":"TOKEN","content":"Hello "}

            data:{"type":"TOKEN","content":"from "}

            data:{"type":"TOKEN","content":"Token "}

            data:{"type":"TOKEN","content":"Bandit! 🤠 "}

            data:{"type":"TOKEN","content":"You said: "}

            data:{"type":"TOKEN","content":"Hello World!"}

            data:{"type":"DONE","content":null}

            """;
        assertEquals(expected, response.asString());
    }
}
