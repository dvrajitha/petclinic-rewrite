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
class PetApiResourceTest {

    private int ownerId;
    private int petTypeId;

    @BeforeEach
    void setUp() {
        String unique = "PetT" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Test", "lastName", unique,
            "address", "1 St", "city", "City", "telephone", "5555555555"
        );
        ownerId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(ownerBody).when().post("/api/owners")
            .then().statusCode(201).extract().path("id");

        petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200).extract().path("[0].id");
    }

    @Test
    void addPet_validRequest_returns201() {
        Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Leo"))
            .body("type.id", equalTo(petTypeId));
    }

    @Test
    void addPet_ownerNotFound_returns404() {
        Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/999999/pets")
            .then().statusCode(404);
    }

    @Test
    void updatePet_validRequest_returns200() {
        Map<String, Object> addBody = Map.of("name", "Original", "birthDate", "2010-01-01", "typeId", petTypeId);
        int petId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(addBody).when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201).extract().path("id");

        Map<String, Object> updateBody = Map.of("name", "Updated", "birthDate", "2011-06-15", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(updateBody)
            .when().put("/api/owners/" + ownerId + "/pets/" + petId)
            .then()
            .statusCode(200)
            .body("name", equalTo("Updated"));
    }

}
