package petclinic.api;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

class PetTypeApiTest extends BaseTest {

    @Test
    void listPetTypes_returnsNonEmptyList() {
        given().accept("application/json")
            .when().get("/api/pettypes")
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThan(0)))
            .body("[0].id", notNullValue())
            .body("[0].name", notNullValue());
    }

}
