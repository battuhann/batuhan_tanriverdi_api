package com.petstore.tests;

import com.petstore.base.BaseTest;
import com.petstore.helper.PetHelper;
import com.petstore.model.Pet;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for POST /pet endpoint
 * API 1: Add a new pet to the store
 */
public class CreatePetTest extends BaseTest {

    private final List<Long> createdPetIds = new ArrayList<>();

    @AfterClass
    public void cleanup() {
        for (Long id : createdPetIds) {
            deletePetQuietly(id);
        }
    }

    @Test(description = "Positive - Create a pet with all valid fields")
    public void createPetWithAllFields() {
        Pet pet = PetHelper.createDefaultPet();

        given()
                .spec(spec)
                .body(pet)
        .when()
                .post("/pet")
        .then()
                .statusCode(200)
                .body("id", equalTo((int) pet.getId()))
                .body("name", equalTo(pet.getName()))
                .body("status", equalTo(pet.getStatus()))
                .body("category.name", equalTo(pet.getCategory().getName()))
                .body("tags[0].name", equalTo(pet.getTags().get(0).getName()))
                .body("photoUrls[0]", equalTo(pet.getPhotoUrls().get(0)));

        createdPetIds.add(pet.getId());
    }

    @Test(description = "Negative - Send plain text instead of JSON")
    public void createPetWithInvalidContentType() {
        Response response = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.TEXT)
                .body("this is not json")
        .when()
                .post("/pet");

        int status = response.statusCode();
        Assert.assertTrue(
                status == 400 || status == 405 || status == 415 || status == 500,
                "Expected 4xx/5xx error but got: " + status
        );
    }
}
