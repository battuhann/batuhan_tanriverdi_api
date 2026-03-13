package com.petstore.tests;

import com.petstore.base.BaseTest;
import com.petstore.helper.PetHelper;
import com.petstore.model.Pet;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * Tests for DELETE /pet/{petId} endpoint
 * API 6: Delete a pet
 */
public class DeletePetTest extends BaseTest {

    @Test(description = "Positive - Delete an existing pet and verify it is gone")
    public void deleteExistingPet() {
        // Create a pet first
        Pet pet = PetHelper.createDefaultPet();
        given().spec(spec).body(pet).post("/pet").then().statusCode(200);

        // Delete the pet
        int deleteStatus = getStatusCode("DELETE", "/pet/" + pet.getId());
        Assert.assertEquals(deleteStatus, 200, "Delete should return 200");

        // Verify the pet no longer exists
        int getStatus = getStatusCode("GET", "/pet/" + pet.getId());
        Assert.assertEquals(getStatus, 404, "Deleted pet should return 404");
    }

    @Test(description = "Negative - Delete a non-existing pet")
    public void deleteNonExistingPet() {
        int status = getStatusCode("DELETE", "/pet/999999999");
        Assert.assertEquals(status, 404, "Non-existing pet delete should return 404");
    }

    @Test(description = "Negative - Delete the same pet twice")
    public void deleteSamePetTwice() {
        // Create and delete a pet
        Pet pet = PetHelper.createDefaultPet();
        given().spec(spec).body(pet).post("/pet").then().statusCode(200);

        int firstDelete = getStatusCode("DELETE", "/pet/" + pet.getId());
        Assert.assertEquals(firstDelete, 200, "First delete should return 200");

        // Try to delete again
        int secondDelete = getStatusCode("DELETE", "/pet/" + pet.getId());
        Assert.assertEquals(secondDelete, 404, "Second delete should return 404");
    }
}
