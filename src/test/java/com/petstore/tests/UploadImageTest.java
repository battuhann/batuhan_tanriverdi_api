package com.petstore.tests;

import com.petstore.base.BaseTest;
import com.petstore.helper.PetHelper;
import com.petstore.model.Pet;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for POST /pet/{petId}/uploadImage endpoint
 * API 7: Upload an image for a pet
 */
public class UploadImageTest extends BaseTest {

    private Pet existingPet;
    private File tempImage;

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

        // Create a temporary file to use as image upload
        try {
            tempImage = File.createTempFile("test-pet-image", ".jpg");
            tempImage.deleteOnExit();
            try (FileWriter writer = new FileWriter(tempImage)) {
                writer.write("fake image content for testing");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create temp file", e);
        }
    }

    @AfterClass
    public void cleanup() {
        if (existingPet != null) {
            deletePetQuietly(existingPet.getId());
        }
        if (tempImage != null && tempImage.exists()) {
            tempImage.delete();
        }
    }

    @Test(description = "Positive - Upload image for an existing pet")
    public void uploadImageForExistingPet() {
        given()
                .baseUri(BASE_URL)
                .accept("application/json")
                .contentType("multipart/form-data")
                .multiPart("additionalMetadata", "test image")
                .multiPart("file", tempImage, "image/jpeg")
        .when()
                .post("/pet/" + existingPet.getId() + "/uploadImage")
        .then()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", containsString("File uploaded"));
    }

    @Test(description = "Negative - Upload image for a non-existing pet")
    public void uploadImageForNonExistingPet() {
        Response response = given()
                .baseUri(BASE_URL)
                .accept("application/json")
                .contentType("multipart/form-data")
                .multiPart("additionalMetadata", "test image")
                .multiPart("file", tempImage, "image/jpeg")
        .when()
                .post("/pet/999999999/uploadImage");

        int status = response.statusCode();
        Assert.assertTrue(
                status == 200 || status == 404,
                "Expected 200 or 404 but got: " + status
        );
    }
}
