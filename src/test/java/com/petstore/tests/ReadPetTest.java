package com.petstore.tests;

import com.petstore.base.BaseTest;
import com.petstore.helper.PetHelper;
import com.petstore.model.Pet;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for GET /pet/{petId} and GET /pet/findByStatus endpoints
 * API 2: Find pet by ID
 * API 3: Find pets by status
 */
public class ReadPetTest extends BaseTest {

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

    // ==================== GET /pet/{petId} ====================

    @Test(description = "Positive - Get pet by valid id and verify all fields")
    public void getPetByValidId() {
        given()
                .spec(spec)
        .when()
                .get("/pet/" + existingPet.getId())
        .then()
                .statusCode(200)
                .body("id", equalTo((int) existingPet.getId()))
                .body("name", equalTo(existingPet.getName()))
                .body("status", equalTo(existingPet.getStatus()))
                .body("category.name", equalTo(existingPet.getCategory().getName()))
                .body("tags[0].name", equalTo(existingPet.getTags().get(0).getName()))
                .body("photoUrls[0]", equalTo(existingPet.getPhotoUrls().get(0)));
    }

    @Test(description = "Negative - Get non-existing pet returns 404")
    public void getPetByNonExistingId() {
        int status = getStatusCode("GET", "/pet/999999999");
        Assert.assertEquals(status, 404, "Non-existing pet should return 404");
    }

    // ==================== GET /pet/findByStatus ====================

    @Test(description = "Positive - Find pets by status 'available'")
    public void findPetsByStatusAvailable() {
        given()
                .spec(spec)
                .queryParam("status", "available")
        .when()
                .get("/pet/findByStatus")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class))
                .body("status", everyItem(equalTo("available")));
    }

    @Test(description = "Negative - Find pets with invalid status value")
    public void findPetsByInvalidStatus() {
        given()
                .spec(spec)
                .queryParam("status", "nonexistent_status")
        .when()
                .get("/pet/findByStatus")
        .then()
                .statusCode(200)
                .body("$", instanceOf(java.util.List.class))
                .body("$", hasSize(0));
    }
}
