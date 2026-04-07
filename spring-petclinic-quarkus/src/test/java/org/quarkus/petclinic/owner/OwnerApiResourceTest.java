package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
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

@QuarkusTest
class OwnerApiResourceTest {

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
        return given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void listOwners_returnsPagedResponse() {
        given().accept("application/json")
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("currentPage", equalTo(1))
            .body("totalItems", notNullValue());
    }

    @Test
    void createOwner_validRequest_returns201() {
        Map<String, String> body = uniqueOwnerBody();

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(201)
            .header("Location", not(emptyOrNullString()))
            .body("id", notNullValue())
            .body("firstName", equalTo("Contract"))
            .body("pets", notNullValue());
    }

    @Test
    void createOwner_blankFirstName_returns400() {
        Map<String, String> body = Map.of(
            "firstName", "",
            "lastName", "Davis",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400))
            .body("errors", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    void getOwner_found_returnsDetail() {
        int id = createOwner(uniqueOwnerBody());

        given().accept("application/json")
            .when().get("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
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

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(updateBody)
            .when().put("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("firstName", equalTo("Updated"))
            .body("city", equalTo("Newtown"));
    }

}
