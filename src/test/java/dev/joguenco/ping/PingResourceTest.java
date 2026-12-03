package dev.joguenco.ping;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class PingResourceTest {

    @Test
    void shouldRespondWithoutApiKey() {
        given().when().get("/ping").then().statusCode(200).body("message", is("pong"));
    }
}
