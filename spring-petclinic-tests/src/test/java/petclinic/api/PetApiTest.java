package petclinic.api;

import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class PetApiTest extends BaseTest {

    private int ownerId;
    private int petTypeId;

    @BeforeEach
    void setUp() {
        // Create a fresh owner for each test
        String unique = "Pet" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Pet",
            "lastName", unique,
            "address", "1 Pet St",
            "city", "Petville",
            "telephone", "5555555555"
        );
        ownerId = jsonRequest()
            .body(ownerBody)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");

        // Get a pet type id from the API
        petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200)
            .extract().path("[0].id");
    }

    @Test
    void addPet_validRequest_returns201() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Leo"))
            .body("birthDate", equalTo("2010-09-07"))
            .body("type.id", equalTo(petTypeId));
    }

    @Test
    void addPet_ownerNotFound_returns404() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/999999/pets")
            .then()
            .statusCode(404);
    }

    @Test
    void updatePet_validRequest_returns200() {
        // First add a pet
        Map<String, Object> addBody = Map.of(
            "name", "OriginalName",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );
        int petId = jsonRequest()
            .body(addBody)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201)
            .extract().path("id");

        // Then update it
        Map<String, Object> updateBody = Map.of(
            "name", "UpdatedName",
            "birthDate", "2011-01-15",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(updateBody)
            .when().put("/api/owners/" + ownerId + "/pets/" + petId)
            .then()
            .statusCode(200)
            .body("id", equalTo(petId))
            .body("name", equalTo("UpdatedName"))
            .body("birthDate", equalTo("2011-01-15"));
    }

    @Test
    void updatePet_petNotFound_returns404() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().put("/api/owners/" + ownerId + "/pets/999999")
            .then()
            .statusCode(404);
    }

}
