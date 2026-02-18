package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class LegacyStoreManagerGatewayTest {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  @Test
  @DisplayName("Should create store on legacy system without throwing exception")
  void testCreateStoreOnLegacySystemSuccess() {
    Store store = new Store("CREATE_TEST_" + System.currentTimeMillis());
    store.quantityProductsInStock = 15;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "createStoreOnLegacySystem should not throw exception");
  }

  @Test
  @DisplayName("Should update store on legacy system without throwing exception")
  void testUpdateStoreOnLegacySystemSuccess() {
    Store store = new Store("UPDATE_TEST_" + System.currentTimeMillis());
    store.quantityProductsInStock = 25;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.updateStoreOnLegacySystem(store),
        "updateStoreOnLegacySystem should not throw exception");
  }

  @Test
  @DisplayName("Should delete store on legacy system without throwing exception")
  void testDeleteStoreOnLegacySystemSuccess() {
    Store store = new Store("DELETE_TEST_" + System.currentTimeMillis());
    store.quantityProductsInStock = 5;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.deleteStoreOnLegacySystem(store),
        "deleteStoreOnLegacySystem should not throw exception");
  }

  @Test
  @DisplayName("Should handle store with zero quantity products")
  void testStoreWithZeroQuantityProducts() {
    Store store = new Store("ZERO_QTY_" + System.currentTimeMillis());
    store.quantityProductsInStock = 0;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with zero quantity");
  }

  @Test
  @DisplayName("Should handle store with large quantity products")
  void testStoreWithLargeQuantityProducts() {
    Store store = new Store("LARGE_QTY_" + System.currentTimeMillis());
    store.quantityProductsInStock = 999999;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with large quantity");
  }

  @Test
  @DisplayName("Should handle store with negative quantity products")
  void testStoreWithNegativeQuantityProducts() {
    Store store = new Store("NEGATIVE_QTY_" + System.currentTimeMillis());
    store.quantityProductsInStock = -10;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with negative quantity");
  }

  @Test
  @DisplayName("Should handle store with special characters in name")
  void testStoreWithSpecialCharactersInName() {
    Store store = new Store("STORE-SPECIAL_@!" + System.currentTimeMillis());
    store.quantityProductsInStock = 3;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with special characters");
  }

  @Test
  @DisplayName("Should handle store with long name")
  void testStoreWithLongName() {
    Store store = new Store("VERY_LONG_STORE_NAME_WITH_MULTIPLE_SEGMENTS_" + System.currentTimeMillis());
    store.quantityProductsInStock = 10;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with long name");
  }

  @Test
  @DisplayName("Should handle store with minimum name length")
  void testStoreWithMinimumNameLength() {
    Store store = new Store("A");
    store.quantityProductsInStock = 5;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with minimal name");
  }

  @Test
  @DisplayName("Should call create operation multiple times independently")
  void testMultipleCreateOperations() {
    Store store1 = new Store("MULTI_1_" + System.currentTimeMillis());
    store1.quantityProductsInStock = 5;

    Store store2 = new Store("MULTI_2_" + System.currentTimeMillis());
    store2.quantityProductsInStock = 10;

    assertDoesNotThrow(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store1));
    assertDoesNotThrow(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store2));
  }

  @Test
  @DisplayName("Should maintain store integrity after create operation")
  void testStoreIntegrityAfterCreate() {
    Store originalStore = new Store("INTEGRITY_CREATE_" + System.currentTimeMillis());
    originalStore.quantityProductsInStock = 42;

    String originalName = originalStore.name;
    int originalQuantity = originalStore.quantityProductsInStock;

    legacyStoreManagerGateway.createStoreOnLegacySystem(originalStore);

    assertEquals(originalName, originalStore.name, "Store name should not be modified");
    assertEquals(originalQuantity, originalStore.quantityProductsInStock, "Store quantity should not be modified");
  }

  @Test
  @DisplayName("Should maintain store integrity after update operation")
  void testStoreIntegrityAfterUpdate() {
    Store originalStore = new Store("INTEGRITY_UPDATE_" + System.currentTimeMillis());
    originalStore.quantityProductsInStock = 55;

    String originalName = originalStore.name;
    int originalQuantity = originalStore.quantityProductsInStock;

    legacyStoreManagerGateway.updateStoreOnLegacySystem(originalStore);

    assertEquals(originalName, originalStore.name, "Store name should not be modified");
    assertEquals(originalQuantity, originalStore.quantityProductsInStock, "Store quantity should not be modified");
  }

  @Test
  @DisplayName("Should maintain store integrity after delete operation")
  void testStoreIntegrityAfterDelete() {
    Store originalStore = new Store("INTEGRITY_DELETE_" + System.currentTimeMillis());
    originalStore.quantityProductsInStock = 20;

    String originalName = originalStore.name;
    int originalQuantity = originalStore.quantityProductsInStock;

    legacyStoreManagerGateway.deleteStoreOnLegacySystem(originalStore);

    assertEquals(originalName, originalStore.name, "Store name should not be modified");
    assertEquals(originalQuantity, originalStore.quantityProductsInStock, "Store quantity should not be modified");
  }

  @Test
  @DisplayName("Should handle sequential create and update operations")
  void testSequentialCreateAndUpdate() {
    Store store = new Store("SEQUENCE_" + System.currentTimeMillis());
    store.quantityProductsInStock = 10;

    assertDoesNotThrow(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store));
    
    store.quantityProductsInStock = 20;
    assertDoesNotThrow(() -> legacyStoreManagerGateway.updateStoreOnLegacySystem(store));
  }

  @Test
  @DisplayName("Should handle sequential create and delete operations")
  void testSequentialCreateAndDelete() {
    Store store = new Store("DELETE_SEQUENCE_" + System.currentTimeMillis());
    store.quantityProductsInStock = 15;

    assertDoesNotThrow(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store));
    assertDoesNotThrow(() -> legacyStoreManagerGateway.deleteStoreOnLegacySystem(store));
  }

  @Test
  @DisplayName("Should handle all three operations on same store")
  void testAllOperationsOnSameStore() {
    Store store = new Store("ALL_OPS_" + System.currentTimeMillis());
    store.quantityProductsInStock = 8;

    assertDoesNotThrow(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store));
    
    store.quantityProductsInStock = 16;
    assertDoesNotThrow(() -> legacyStoreManagerGateway.updateStoreOnLegacySystem(store));
    
    assertDoesNotThrow(() -> legacyStoreManagerGateway.deleteStoreOnLegacySystem(store));
  }

  @Test
  @DisplayName("Should handle store with name containing spaces")
  void testStoreWithNameContainingSpaces() {
    Store store = new Store("STORE WITH SPACES " + System.currentTimeMillis());
    store.quantityProductsInStock = 7;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store name with spaces");
  }

  @Test
  @DisplayName("Should handle store with numeric name")
  void testStoreWithNumericName() {
    Store store = new Store("12345" + System.currentTimeMillis());
    store.quantityProductsInStock = 12;

    assertDoesNotThrow(
        () -> legacyStoreManagerGateway.createStoreOnLegacySystem(store),
        "Should handle store with numeric name");
  }
}
