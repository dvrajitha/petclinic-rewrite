package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class VisitApiResourceTest {

    private int ownerId;
    private int petId;

    @BeforeEach
    void setUp() {
        String unique = "VstT" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Test", "lastName", unique,
            "address", "1 St", "city", "City", "telephone", "5555555555"
        );
        ownerId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(ownerBody).when().post("/api/owners")
            .then().statusCode(201).extract().path("id");

        int petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200).extract().path("[0].id");

        Map<String, Object> petBody = Map.of("name", "TestPet", "birthDate", "2015-01-01", "typeId", petTypeId);
        petId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(petBody).when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201).extract().path("id");
    }

    @Test
    void addVisit_validRequest_returns201() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "annual checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("date", equalTo("2024-03-15"))
            .body("description", equalTo("annual checkup"));
    }

    @Test
    void addVisit_ownerNotFound_returns404() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/999999/pets/" + petId + "/visits")
            .then().statusCode(404);
    }

    @Test
    void addVisit_petNotFound_returns404() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/999999/visits")
            .then().statusCode(404);
    }

    @Test
    void addVisit_blankDescription_returns400() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

}
