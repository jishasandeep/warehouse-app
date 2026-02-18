package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class StoreResourceTest {

  @Test
  void listStores() {
    given()
        .when()
        .get("/stores")
        .then()
        .statusCode(200)
        .body("size()", greaterThan(0));
  }

  @Test
  void getSingleStore_Success() {
    // Create a store first
    String createPayload = "{\"name\":\"GET_SINGLE_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":5}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Get the store by ID
    given()
        .when()
        .get("/stores/" + storeId)
        .then()
        .statusCode(200)
        .body("id", equalTo(storeId));
  }

  @Test
  void getSingleStore_NotFound() {
    given()
        .when()
        .get("/stores/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void createStore_Success() {
    String payload = "{\"name\":\"NEW_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .body("quantityProductsInStock", equalTo(10));
  }

  @Test
  void createStore_WithProvidedId() {
    String payload = "{\"id\":999,\"name\":\"INVALID_STORE\",\"quantityProductsInStock\":5}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/stores")
        .then()
        .statusCode(422);
  }

  @Test
  void createStore_MissingName() {
    String payload = "{\"quantityProductsInStock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201);
  }

  @Test
  void createStore_EmptyName() {
    String payload = "{\"name\":\"\",\"quantityProductsInStock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201);
  }

  @Test
  void updateStore_Success() {
    // Create a store first
    String createPayload = "{\"name\":\"UPDATE_TEST_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":5}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Update the store
    String updatePayload = "{\"name\":\"UPDATED_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":50}";
    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/stores/" + storeId)
        .then()
        .statusCode(200)
        .body("quantityProductsInStock", equalTo(50));
  }

  @Test
  void updateStore_MissingName() {
    // Create a store first
    String createPayload = "{\"name\":\"UPDATE_MISSING_NAME_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":5}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Try to update without name
    String updatePayload = "{\"quantityProductsInStock\":100}";
    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/stores/" + storeId)
        .then()
        .statusCode(422);
  }

  @Test
  void updateStore_NotFound() {
    String updatePayload = "{\"name\":\"UPDATED_STORE\",\"quantityProductsInStock\":100}";

    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/stores/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void patchStore_Success() {
    // Create a store first
    String createPayload = "{\"name\":\"PATCH_TEST_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":5}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Patch the store
    String patchPayload = "{\"name\":\"PATCHED_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":75}";
    given()
        .contentType("application/json")
        .body(patchPayload)
        .when()
        .patch("/stores/" + storeId)
        .then()
        .statusCode(200)
        .body("quantityProductsInStock", equalTo(75));
  }

  @Test
  void patchStore_MissingName() {
    // Create a store first
    String createPayload = "{\"name\":\"PATCH_MISSING_NAME_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":5}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Try to patch without name
    String patchPayload = "{\"quantityProductsInStock\":100}";
    given()
        .contentType("application/json")
        .body(patchPayload)
        .when()
        .patch("/stores/" + storeId)
        .then()
        .statusCode(422);
  }

  @Test
  void patchStore_NotFound() {
    String patchPayload = "{\"name\":\"PATCHED_STORE\",\"quantityProductsInStock\":100}";

    given()
        .contentType("application/json")
        .body(patchPayload)
        .when()
        .patch("/stores/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void deleteStore_Success() {
    // Create a store first
    String createPayload = "{\"name\":\"DELETE_TEST_STORE_" + System.currentTimeMillis() + "\",\"quantityProductsInStock\":10}";
    Integer storeId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/stores")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Delete the store
    given()
        .when()
        .delete("/stores/" + storeId)
        .then()
        .statusCode(204);

    // Verify store is deleted
    given()
        .when()
        .get("/stores/" + storeId)
        .then()
        .statusCode(404);
  }

  @Test
  void deleteStore_NotFound() {
    given()
        .when()
        .delete("/stores/9999")
        .then()
        .statusCode(404);
  }
}
