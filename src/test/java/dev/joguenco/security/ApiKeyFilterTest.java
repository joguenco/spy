package dev.joguenco.security;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ApiKeyFilterTest {

    @Test
    void shouldRejectProtectedRequestWithoutKey() {
        given().when().get("/statistic").then().statusCode(401);
    }

    @Test
    void shouldRejectProtectedRequestWithWrongKey() {
        given().header("X-API-KEY", "wrong-key").when().get("/statistic").then().statusCode(401);
    }

    @Test
    void shouldAllowProtectedRequestWithValidKey() {
        given().header("X-API-KEY", "test-api-key").when().get("/statistic").then().statusCode(200);
    }

    @Test
    void shouldDocumentApiKeySecurityInOpenApi() {
        given().when()
                .get("/q/openapi?format=json")
                .then()
                .statusCode(200)
                .body("components.securitySchemes.'X-API-KEY'.type", is("apiKey"))
                .body("components.securitySchemes.'X-API-KEY'.name", is("X-API-KEY"))
                .body("components.securitySchemes.'X-API-KEY'.in", is("header"))
                .body("security[0].'X-API-KEY'", notNullValue())
                .body("paths.'/ping'.get.security", is(empty()));
    }
}
