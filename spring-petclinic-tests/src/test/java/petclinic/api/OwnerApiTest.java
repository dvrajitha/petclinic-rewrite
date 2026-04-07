package petclinic.api;

import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class OwnerApiTest extends BaseTest {

    /** Creates an owner with a unique last name to avoid collisions across test runs. */
    private Map<String, String> uniqueOwnerBody() {
        String unique = "Test" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return Map.of(
            "firstName", "Contract",
            "lastName", unique,
            "address", "1 Test St",
            "city", "Testville",
            "telephone", "5555555555"
        );
    }

    private int createOwner(Map<String, String> body) {
        return jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void listOwners_defaultPage_returnsPagedResponse() {
        given().accept("application/json")
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("currentPage", equalTo(1))
            .body("totalPages", notNullValue())
            .body("totalItems", notNullValue());
    }

    @Test
    void listOwners_withLastName_filtersResults() {
        Map<String, String> body = uniqueOwnerBody();
        createOwner(body);
        String lastName = body.get("lastName");

        given().accept("application/json")
            .queryParam("lastName", lastName)
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", hasSize(greaterThanOrEqualTo(1)))
            .body("content[0].lastName", equalTo(lastName));
    }

    @Test
    void createOwner_validRequest_returns201WithBody() {
        Map<String, String> body = uniqueOwnerBody();

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(201)
            .header("Location", not(emptyOrNullString()))
            .body("id", notNullValue())
            .body("firstName", equalTo("Contract"))
            .body("telephone", equalTo("5555555555"))
            .body("pets", notNullValue());
    }

    @Test
    void createOwner_blankFirstName_returns400WithErrors() {
        Map<String, String> body = Map.of(
            "firstName", "",
            "lastName", "Davis",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400))
            .body("errors", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    void createOwner_invalidTelephone_returns400() {
        Map<String, String> body = Map.of(
            "firstName", "Test",
            "lastName", "User",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "not-a-phone"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

    @Test
    void getOwner_found_returnsDetail() {
        Map<String, String> body = uniqueOwnerBody();
        int id = createOwner(body);

        given().accept("application/json")
            .when().get("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
            .body("lastName", equalTo(body.get("lastName")))
            .body("pets", notNullValue());
    }

    @Test
    void getOwner_notFound_returns404() {
        given().accept("application/json")
            .when().get("/api/owners/999999")
            .then()
            .statusCode(404)
            .body("status", equalTo(404));
    }

    @Test
    void updateOwner_validRequest_returns200() {
        Map<String, String> createBody = uniqueOwnerBody();
        int id = createOwner(createBody);

        Map<String, String> updateBody = Map.of(
            "firstName", "Updated",
            "lastName", createBody.get("lastName"),
            "address", "2 New St",
            "city", "Newtown",
            "telephone", "6666666666"
        );

        jsonRequest()
            .body(updateBody)
            .when().put("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
            .body("firstName", equalTo("Updated"))
            .body("city", equalTo("Newtown"));
    }

    @Test
    void updateOwner_notFound_returns404() {
        Map<String, String> body = Map.of(
            "firstName", "Test",
            "lastName", "User",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        jsonRequest()
            .body(body)
            .when().put("/api/owners/999999")
            .then()
            .statusCode(404);
    }

}
