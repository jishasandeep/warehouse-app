package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import java.util.UUID;

import org.junit.jupiter.api.Test;

@QuarkusIntegrationTest
public class WarehouseE2EIT {

  @Test
  void warehouseLifecycle_endToEnd() {
    String id = "MWH.E2E." + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    String payload =
        "{\"id\":\"" + id + "\",\"location\":\"ZWOLLE-002\",\"capacity\":20,\"stock\":10}";

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("/warehouse")
        .then()
        .statusCode(200)
        .body("id", equalTo(id));

    given()
        .when()
        .get("/warehouse/" + id)
        .then()
        .statusCode(200)
        .body("id", equalTo(id));

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .put("/warehouse/" + id)
        .then()
        .statusCode(200)
        .body("id", equalTo(id));

    given().when().delete("/warehouse/" + id).then().statusCode(204);

    given()
        .when()
        .get("/warehouse")
        .then()
        .statusCode(200)
        .body(not(containsString(id)));
  }
}
