package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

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
        .body(containsString("HAARLEM"));
  }

  @Test
  void updateStore() {
    String payload = "{\"name\":\"HAARLEM-NEW\",\"quantityProductsInStock\":20}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .put("/stores/1")
        .then()
        .statusCode(200)
        .body("name", equalTo("HAARLEM-NEW"));
  }
}
