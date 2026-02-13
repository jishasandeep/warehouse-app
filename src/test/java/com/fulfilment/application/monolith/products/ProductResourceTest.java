package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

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
      .body("name", hasItem("KALLAX"));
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
