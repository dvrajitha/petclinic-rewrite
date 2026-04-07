package org.quarkus.petclinic.vet;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class VetApiResourceTest {

    @Test
    void listVets_returnsVetsWithSpecialties() {
        given().accept("application/json")
            .when().get("/api/vets")
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThanOrEqualTo(1)))
            .body("[0].id", notNullValue())
            .body("[0].firstName", notNullValue())
            .body("[0].specialties", notNullValue());
    }

}
