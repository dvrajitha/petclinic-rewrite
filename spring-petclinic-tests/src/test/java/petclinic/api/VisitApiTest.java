package petclinic.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class VisitApiTest extends BaseTest {

    private int ownerId;
    private int petId;

    @BeforeEach
    void setUp() {
        // Create owner
        String unique = "Visit" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Visit",
            "lastName", unique,
            "address", "1 Visit St",
            "city", "Visitville",
            "telephone", "5555555555"
        );
        ownerId = jsonRequest()
            .body(ownerBody)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");

        // Get a pet type
        int petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200)
            .extract().path("[0].id");

        // Create a pet
        Map<String, Object> petBody = Map.of(
            "name", "VisitPet",
            "birthDate", "2015-01-01",
            "typeId", petTypeId
        );
        petId = jsonRequest()
            .body(petBody)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void addVisit_validRequest_returns201() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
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
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/999999/pets/" + petId + "/visits")
            .then()
            .statusCode(404);
    }

    @Test
    void addVisit_petNotFound_returns404() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/999999/visits")
            .then()
            .statusCode(404);
    }

    @Test
    void addVisit_blankDescription_returns400() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", ""
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

    @Test
    void visitAppearsInOwnerDetail_afterAdding() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "checkup after adding"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then().statusCode(201);

        given().accept("application/json")
            .when().get("/api/owners/" + ownerId)
            .then()
            .statusCode(200)
            .body("pets[0].visits[0].description", equalTo("checkup after adding"));
    }

}
