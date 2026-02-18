package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductResourceTest {

  @Test
  void listProducts() {
    given()
        .when()
        .get("/product")
        .then()
        .statusCode(200)
        .body("size()", greaterThan(0));
  }

  @Test
  void getSingleProduct_Success() {
    // Create a product first
    String createPayload = "{\"name\":\"GET_SINGLE_PRODUCT_" + System.currentTimeMillis() + "\",\"stock\":10}";
    Integer productId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Get the product by ID
    given()
        .when()
        .get("/product/" + productId)
        .then()
        .statusCode(200)
        .body("id", equalTo(productId));
  }

  @Test
  void getSingleProduct_NotFound() {
    given()
        .when()
        .get("/product/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void createProduct_Success() {
    String payload = "{\"name\":\"NEW_PRODUCT_" + System.currentTimeMillis() + "\",\"stock\":10,\"price\":25.50}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .body("stock", equalTo(10));
  }

  @Test
  void createProduct_MissingName() {
    String payload = "{\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(422);
  }

  @Test
  void createProduct_EmptyName() {
    String payload = "{\"name\":\"\",\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(422);
  }

  @Test
  void createProduct_WithProvidedId() {
    String payload = "{\"id\":999,\"name\":\"INVALID_PRODUCT\",\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(422);
  }

  @Test
  void createProduct_Idempotent() {
    String productName = "IDEMPOTENT_PRODUCT_" + System.currentTimeMillis();
    String payload = "{\"name\":\"" + productName + "\",\"stock\":5}";

    // Create first time
    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .body("name", equalTo(productName));

    // Create again with same name - should return existing
    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(200)
        .body("name", equalTo(productName));
  }

  @Test
  void updateProduct_Success() {
    // Create a product first
    String createPayload = "{\"name\":\"UPDATE_TEST_PRODUCT_" + System.currentTimeMillis() + "\",\"stock\":10}";
    Integer productId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Update the product
    String updatePayload = "{\"name\":\"UPDATED_PRODUCT_" + System.currentTimeMillis() + "\",\"stock\":100,\"price\":50.00,\"description\":\"Updated description\"}";
    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/product/" + productId)
        .then()
        .statusCode(200)
        .body("stock", equalTo(100));
  }

  @Test
  void updateProduct_MissingName() {
    // Create a product first
    String createPayload = "{\"name\":\"UPDATE_MISSING_NAME_" + System.currentTimeMillis() + "\",\"stock\":10}";
    Integer productId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Try to update without name
    String updatePayload = "{\"stock\":100}";
    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/product/" + productId)
        .then()
        .statusCode(422);
  }

  @Test
  void updateProduct_NotFound() {
    String updatePayload = "{\"name\":\"UPDATED_PRODUCT\",\"stock\":100}";

    given()
        .contentType("application/json")
        .body(updatePayload)
        .when()
        .put("/product/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void deleteProduct_Success() {
    // Create a product first
    String createPayload = "{\"name\":\"DELETE_TEST_PRODUCT_" + System.currentTimeMillis() + "\",\"stock\":10}";
    Integer productId = given()
        .contentType("application/json")
        .body(createPayload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Delete the product
    given()
        .when()
        .delete("/product/" + productId)
        .then()
        .statusCode(204);

    // Verify product is deleted
    given()
        .when()
        .get("/product/" + productId)
        .then()
        .statusCode(404);
  }

  @Test
  void deleteProduct_NotFound() {
    given()
        .when()
        .delete("/product/9999")
        .then()
        .statusCode(404);
  }

  @Test
  void createProduct_isIdempotentByName() {
    String payload = "{\"name\":\"BILLY\",\"stock\":2}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(201)
        .body("name", equalTo("BILLY"));

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/product")
        .then()
        .statusCode(200)
        .body("name", equalTo("BILLY"));
  }
}
