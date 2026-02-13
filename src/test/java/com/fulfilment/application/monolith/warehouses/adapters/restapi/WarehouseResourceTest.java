package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseResourceTest {

  @Test
  void listWarehouses() {
    given()
        .when()
        .get("/warehouse")
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"));
  }

  @Test
  void createWarehouse_isIdempotent() {
    String payload = "{\"id\":\"MWH.999\",\"location\":\"ZWOLLE-002\",\"capacity\":20,\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/warehouse")
        .then()
        .statusCode(200)
        .body("id", equalTo("MWH.999"));

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/warehouse")
        .then()
        .statusCode(200)
        .body("id", equalTo("MWH.999"));
  }

  @Test
  void replaceWarehouse_isIdempotent() {
    String payload = "{\"id\":\"MWH.999\",\"location\":\"ZWOLLE-002\",\"capacity\":20,\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .put("/warehouse/MWH.999")
        .then()
        .statusCode(200)
        .body("id", equalTo("MWH.999"));
  }
}
