package io.github.hstefanov1.tokenbandit.rest;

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
            data:{"chatId":null,"eventType":"START","content":null}

            data:{"chatId":null,"eventType":"TOKEN","content":"Hello "}

            data:{"chatId":null,"eventType":"TOKEN","content":"from "}

            data:{"chatId":null,"eventType":"TOKEN","content":"Token "}

            data:{"chatId":null,"eventType":"TOKEN","content":"Bandit! 🤠 "}

            data:{"chatId":null,"eventType":"TOKEN","content":"You said: "}

            data:{"chatId":null,"eventType":"TOKEN","content":"Hello World!"}

            data:{"chatId":null,"eventType":"SUCCESS","content":null}

            """;
        assertEquals(expected, response.asString());
    }
}
