package com.petstore.tests;

import com.petstore.base.BaseTest;
import com.petstore.helper.PetHelper;
import com.petstore.model.Pet;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for PUT /pet and POST /pet/{petId} endpoints
 * API 4: Update an existing pet (PUT)
 * API 5: Update a pet with form data (POST)
 */
public class UpdatePetTest extends BaseTest {

    private Pet existingPet;

    @BeforeClass
    @Override
    public void setup() {
        super.setup();
        existingPet = PetHelper.createDefaultPet();

        given()
                .spec(spec)
                .body(existingPet)
        .when()
                .post("/pet")
        .then()
                .statusCode(200);
    }

    @AfterClass
    public void cleanup() {
        if (existingPet != null) {
            deletePetQuietly(existingPet.getId());
        }
    }

    // ==================== PUT /pet ====================

    @Test(description = "Positive - Update pet name via PUT and verify with GET", priority = 1)
    public void updatePetNameViaPut() {
        existingPet.setName("MaxUpdated");

        given()
                .spec(spec)
                .body(existingPet)
        .when()
                .put("/pet")
        .then()
                .statusCode(200)
                .body("name", equalTo("MaxUpdated"))
                .body("id", equalTo((int) existingPet.getId()));

        // Verify the update persisted
        given()
                .spec(spec)
        .when()
                .get("/pet/" + existingPet.getId())
        .then()
                .statusCode(200)
                .body("name", equalTo("MaxUpdated"));
    }

    @Test(description = "Negative - Update with invalid JSON (plain text)", priority = 2)
    public void updatePetWithInvalidJson() {
        int status = sendRequestGetStatus("PUT", "/pet", "this is not json", "text/plain");
        Assert.assertTrue(
                status == 400 || status == 405 || status == 415 || status == 500,
                "Expected 4xx/5xx error but got: " + status
        );
    }

    // ==================== POST /pet/{petId} (form data) ====================

    @Test(description = "Positive - Update pet name and status via POST form data", priority = 3)
    public void updatePetViaPostFormData() {
        given()
                .spec(spec)
                .contentType(ContentType.URLENC)
                .formParam("name", "Rocky")
                .formParam("status", "pending")
        .when()
                .post("/pet/" + existingPet.getId())
        .then()
                .statusCode(200);

        // Verify the update persisted
        given()
                .spec(spec)
        .when()
                .get("/pet/" + existingPet.getId())
        .then()
                .statusCode(200)
                .body("name", equalTo("Rocky"))
                .body("status", equalTo("pending"));

        existingPet.setName("Rocky");
        existingPet.setStatus("pending");
    }

    @Test(description = "Negative - POST form update on non-existing pet", priority = 4)
    public void updateNonExistingPetViaPost() {
        Response response = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.URLENC)
                .formParam("name", "Ghost")
                .formParam("status", "available")
        .when()
                .post("/pet/999999999");

        int status = response.statusCode();
        Assert.assertTrue(
                status == 404 || status == 405,
                "Expected 404 or 405 but got: " + status
        );
    }
}
