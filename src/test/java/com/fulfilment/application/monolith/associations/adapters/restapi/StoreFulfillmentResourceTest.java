package com.fulfilment.application.monolith.associations.adapters.restapi;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class StoreFulfillmentResourceTest {
    
    @Test
    void shouldCreateFulfillmentSuccessfully() {
        // Create a fulfillment
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 1, \"productId\": 1, \"warehouseBusinessUnitCode\": \"WH-TEST-001\"}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(201)
                .body("storeId", equalTo(1))
                .body("productId", equalTo(1))
                .body("warehouseBusinessUnitCode", equalTo("WH-TEST-001"))
                .body("id", notNullValue());
    }
    
    @Test
    void shouldReturnBadRequestWhenMissingRequiredFields() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 1}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(400)
                .body("code", equalTo("INVALID_REQUEST"));
    }
    
    @Test
    void shouldReturnConflictWhenMaxWarehousesPerProductPerStoreExceeded() {
        // Add first warehouse for product in store
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 2, \"productId\": 2, \"warehouseBusinessUnitCode\": \"WH-TEST-002\"}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)));
        
        // Add second warehouse for same product in same store
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 2, \"productId\": 2, \"warehouseBusinessUnitCode\": \"WH-TEST-003\"}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)));
        
        // Try to add third warehouse for same product in same store - should fail
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 2, \"productId\": 2, \"warehouseBusinessUnitCode\": \"WH-TEST-004\"}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(409)
                .body("code", equalTo("MAX_WAREHOUSES_PER_PRODUCT_PER_STORE"))
                .body("storeId", equalTo(2))
                .body("productId", equalTo(2))
                .body("maxAllowed", equalTo(2));
    }
    
    @Test
    void shouldReturnConflictWhenMaxWarehousesPerStoreExceeded() {
        // Add 3 different warehouses to a store (with different products)
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 3, \"productId\": 10, \"warehouseBusinessUnitCode\": \"WH-TEST-010\"}")
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)));
        
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 3, \"productId\": 11, \"warehouseBusinessUnitCode\": \"WH-TEST-011\"}")
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)));
        
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 3, \"productId\": 12, \"warehouseBusinessUnitCode\": \"WH-TEST-012\"}")
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)));
        
        // Try to add a 4th different warehouse - should fail
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 3, \"productId\": 13, \"warehouseBusinessUnitCode\": \"WH-TEST-013\"}")
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(409)
                .body("code", equalTo("MAX_WAREHOUSES_PER_STORE"))
                .body("storeId", equalTo(3))
                .body("maxAllowed", equalTo(3));
    }
    
    @Test
    void shouldReturnConflictWhenMaxProductsPerWarehouseExceeded() {
        String warehouseCode = "WH-TEST-FULL";
        
        // Add 5 different products to a warehouse (across different stores)
        for (int i = 20; i < 25; i++) {
            given()
                    .contentType(ContentType.JSON)
                    .body(String.format("{\"storeId\": %d, \"productId\": %d, \"warehouseBusinessUnitCode\": \"%s\"}", 
                            4, i, warehouseCode))
                    .post("/fulfillments")
                    .then()
                    .statusCode(anyOf(is(201), is(200)));
        }
        
        // Try to add a 6th product - should fail
        given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"storeId\": 4, \"productId\": 25, \"warehouseBusinessUnitCode\": \"%s\"}", warehouseCode))
                .when()
                .post("/fulfillments")
                .then()
                .statusCode(409)
                .body("code", equalTo("MAX_PRODUCTS_PER_WAREHOUSE"))
                .body("warehouseBusinessUnitCode", equalTo(warehouseCode))
                .body("maxAllowed", equalTo(5));
    }
    
    @Test
    void shouldGetAllFulfillments() {
        given()
                .when()
                .get("/fulfillments")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }
    
    @Test
    void shouldGetFulfillmentsByStore() {
        // Create a fulfillment for store 5
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 5, \"productId\": 30, \"warehouseBusinessUnitCode\": \"WH-TEST-020\"}")
                .post("/fulfillments");
        
        // Query by store
        given()
                .when()
                .get("/fulfillments/store/5")
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].storeId", equalTo(5));
    }
    
    @Test
    void shouldGetFulfillmentsByProduct() {
        // Create a fulfillment for product 31
        given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 6, \"productId\": 31, \"warehouseBusinessUnitCode\": \"WH-TEST-021\"}")
                .post("/fulfillments");
        
        // Query by product
        given()
                .when()
                .get("/fulfillments/product/31")
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].productId", equalTo(31));
    }
    
    @Test
    void shouldGetFulfillmentsByWarehouse() {
        String warehouseCode = "WH-TEST-022";
        
        // Create a fulfillment for warehouse
        given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"storeId\": 7, \"productId\": 32, \"warehouseBusinessUnitCode\": \"%s\"}", warehouseCode))
                .post("/fulfillments");
        
        // Query by warehouse
        given()
                .when()
                .get("/fulfillments/warehouse/" + warehouseCode)
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].warehouseBusinessUnitCode", equalTo(warehouseCode));
    }
    
    @Test
    void shouldDeleteFulfillment() {
        // Create a fulfillment
        int fulfillmentId = given()
                .contentType(ContentType.JSON)
                .body("{\"storeId\": 8, \"productId\": 33, \"warehouseBusinessUnitCode\": \"WH-TEST-023\"}")
                .post("/fulfillments")
                .then()
                .statusCode(anyOf(is(201), is(200)))
                .extract()
                .path("id");
        
        // Delete it
        given()
                .when()
                .delete("/fulfillments/" + fulfillmentId)
                .then()
                .statusCode(204);
    }
}
