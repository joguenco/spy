package dev.joguenco.stadistic;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.joguenco.stadistic.model.Detail;
import dev.joguenco.stadistic.model.Stadistic;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StadisticResourceTest {

    private static final String API_KEY = "test-api-key";
    private static final String RESOURCE_USER_PREFIX = "resource-test-";
    private static final String PAGING_USER_PREFIX = "paging-test-";

    @AfterEach
    void deleteCreatedRows() {
        QuarkusTransaction.requiringNew()
                .run(() -> {
                    Detail.delete(
                            """
                            id in (
                                select d.id from Detail d
                                where d.stadistic.userId like ?1 or d.stadistic.userId like ?2
                            )
                            """,
                            RESOURCE_USER_PREFIX + "%",
                            PAGING_USER_PREFIX + "%");
                    Stadistic.delete(
                            "userId like ?1 or userId like ?2",
                            RESOURCE_USER_PREFIX + "%",
                            PAGING_USER_PREFIX + "%");
                });
    }

    @Test
    void shouldCreateAndFindStadistics() {
        String userId = RESOURCE_USER_PREFIX + UUID.randomUUID();

        create(userId, "app-one", "Resource Test", "test");

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic?size=1&sort=-id")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].userId", is(userId));

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic/user/{userId}", userId)
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].application", is("app-one"))
                .body("[0].details.size()", is(1))
                .body("[0].details[0].value", is("test"))
                .body("[0].details[0].date", notNullValue());

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic/application/{application}/user/{userId}", "app-one", userId)
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].userId", is(userId));

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic/application/{application}/user/{userId}", "other-app", userId)
                .then()
                .statusCode(200)
                .body("size()", is(0));
    }

    @Test
    void shouldAppendDetailsToExistingStadistic() {
        String userId = RESOURCE_USER_PREFIX + UUID.randomUUID();
        long createdId = create(userId, "app-one", "Original", "first");
        long existingId = post(userId, "app-one", "Changed", "second", 200);

        assertEquals(createdId, existingId);

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic/user/{userId}", userId)
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].userName", is("Original"))
                .body("[0].details.size()", is(2))
                .body("[0].details.value", hasItems("first", "second"));
    }

    @Test
    void shouldRejectNonNumericStatusCode() {
        String userId = RESOURCE_USER_PREFIX + UUID.randomUUID();

        given().header("X-API-KEY", API_KEY)
                .contentType(APPLICATION_JSON)
                .body(
                        """
                        {"userId":"%s","userName":"Invalid","application":"app-one",
                         "details":[{"statusCode":"not-a-number"}]}
                        """
                                .formatted(userId))
                .when()
                .post("/stadistic")
                .then()
                .statusCode(400)
                .contentType(APPLICATION_JSON)
                .body("error", is("invalid_status_code"))
                .body("message", is("Status code must be a number"));
    }

    @Test
    void shouldReturnJsonErrorWhenDatabaseFails() {
        String userId = RESOURCE_USER_PREFIX + UUID.randomUUID();
        String tooLongValue = "x".repeat(4000);

        given().header("X-API-KEY", API_KEY)
                .contentType(APPLICATION_JSON)
                .body(
                        """
                        {"userId":"%s","userName":"DB Error","application":"app-one",
                         "details":[{"statusCode":200,"value":"%s"}]}
                        """
                                .formatted(userId, tooLongValue))
                .when()
                .post("/stadistic")
                .then()
                .statusCode(500)
                .contentType(APPLICATION_JSON)
                .body("error", is("Error to save stadistic"));
    }

    @Test
    void shouldPaginateAndSortList() {
        String prefix = PAGING_USER_PREFIX + UUID.randomUUID();
        create(prefix + "-a", "app-a", "A", null);
        create(prefix + "-b", "app-b", "B", null);
        create(prefix + "-c", "app-c", "C", null);

        given().header("X-API-KEY", API_KEY)
                .when()
                .get("/stadistic?page=0&size=2")
                .then()
                .statusCode(200)
                .body("size()", is(2));

        List<String> userIds = new ArrayList<>();
        int page = 0;
        while (true) {
            List<Map<String, Object>> batch =
                    given().header("X-API-KEY", API_KEY)
                            .when()
                            .get("/stadistic?page={page}&size=100&sort=-userId", page)
                            .then()
                            .statusCode(200)
                            .extract()
                            .jsonPath()
                            .getList("$");

            batch.stream()
                    .map(item -> (String) item.get("userId"))
                    .filter(id -> id.startsWith(prefix))
                    .forEach(userIds::add);

            if (batch.size() < 100) {
                break;
            }
            page++;
        }

        assertEquals(List.of(prefix + "-c", prefix + "-b", prefix + "-a"), userIds);
    }

    private static long create(
            String userId, String application, String userName, String detailValue) {
        return post(userId, application, userName, detailValue, 201);
    }

    private static long post(
            String userId,
            String application,
            String userName,
            String detailValue,
            int expectedStatus) {
        String details =
                detailValue == null
                        ? ""
                        : """
                        ,"details":[{"statusCode":200,"userAgent":"JUnit","ip":"127.0.0.1","value":"%s"}]
                        """
                                .formatted(detailValue);

        return given().header("X-API-KEY", API_KEY)
                .contentType(APPLICATION_JSON)
                .body(
                        """
                        {"userId":"%s","userName":"%s","application":"%s"%s}
                        """
                                .formatted(userId, userName, application, details))
                .when()
                .post("/stadistic")
                .then()
                .statusCode(expectedStatus)
                .body("id", notNullValue())
                .extract()
                .jsonPath()
                .getLong("id");
    }
}
