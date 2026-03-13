# Petstore API Test Automation

This project is an API test automation framework built with **REST Assured** and **TestNG** for the [Petstore Swagger API](https://petstore.swagger.io/v2).

## Technologies Used

| Technology | Version |
|------------|---------|
| Java | 17 |
| Maven | 3.x |
| REST Assured | 5.4.0 |
| TestNG | 7.9.0 |
| Jackson Databind | 2.17.0 |

## Project Structure

```
src/test/java/com/petstore/
├── base/
│   └── BaseTest.java          # Common test configuration
├── helper/
│   └── PetHelper.java         # Test data factory class
├── model/
│   ├── Category.java           # Category POJO
│   ├── Pet.java                # Pet POJO
│   └── Tag.java                # Tag POJO
└── tests/
    ├── CreatePetTest.java      # POST /pet tests
    ├── ReadPetTest.java        # GET /pet/{petId} & GET /pet/findByStatus tests
    ├── UpdatePetTest.java      # PUT /pet & POST /pet/{petId} tests
    ├── DeletePetTest.java      # DELETE /pet/{petId} tests
    └── UploadImageTest.java    # POST /pet/{petId}/uploadImage tests
```

## Tested API Endpoints

| # | HTTP Method | Endpoint | Description |
|---|-------------|----------|-------------|
| 1 | POST | `/pet` | Add a new pet |
| 2 | GET | `/pet/{petId}` | Find pet by ID |
| 3 | GET | `/pet/findByStatus` | Find pets by status |
| 4 | PUT | `/pet` | Update an existing pet (JSON body) |
| 5 | POST | `/pet/{petId}` | Update a pet with form data |
| 6 | DELETE | `/pet/{petId}` | Delete a pet |
| 7 | POST | `/pet/{petId}/uploadImage` | Upload an image for a pet |

## Test Scenarios

A total of **13 test cases** covering both positive and negative scenarios for each endpoint.

- **CreatePetTest** — Create a pet with all valid fields (positive), send plain text instead of JSON (negative)
- **ReadPetTest** — Get pet by valid ID (positive), get non-existing pet (negative), find pets by valid status (positive), find pets with invalid status (negative)
- **UpdatePetTest** — Update pet name via PUT (positive), update with invalid JSON (negative), update via POST form data (positive), update non-existing pet (negative)
- **DeletePetTest** — Delete an existing pet (positive), delete a non-existing pet (negative), delete the same pet twice (negative)
- **UploadImageTest** — Upload image for an existing pet (positive), upload image for a non-existing pet (negative)

## Prerequisites

- Java 17+
- Maven 3.x

## How to Run

```bash
mvn clean test
```

## Test Reports

After execution, test reports are generated under `target/surefire-reports/`.

## Author

**Batuhan Tanrıverdi**
