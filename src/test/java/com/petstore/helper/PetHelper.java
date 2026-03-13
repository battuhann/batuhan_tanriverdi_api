package com.petstore.helper;

import com.petstore.model.Category;
import com.petstore.model.Pet;
import com.petstore.model.Tag;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class PetHelper {

    private static final Random random = new Random();

    public static Pet createDefaultPet() {
        long id = 100000 + random.nextInt(900000);
        Category category = new Category(1, "Dogs");
        List<String> photoUrls = Arrays.asList("https://example.com/buddy.jpg");
        List<Tag> tags = Arrays.asList(new Tag(1, "friendly"));
        return new Pet(id, category, "Buddy", photoUrls, tags, "available");
    }

    public static Pet createPetWithStatus(String status) {
        Pet pet = createDefaultPet();
        pet.setStatus(status);
        return pet;
    }

    public static Pet createPetWithName(String name) {
        Pet pet = createDefaultPet();
        pet.setName(name);
        return pet;
    }

    public static Pet createPetWithId(long id) {
        Pet pet = createDefaultPet();
        pet.setId(id);
        return pet;
    }
}
