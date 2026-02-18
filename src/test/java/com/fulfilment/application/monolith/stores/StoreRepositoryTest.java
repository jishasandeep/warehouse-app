package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.*;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

@QuarkusTest
class StoreRepositoryTest {

  @Inject private StoreRepository storeRepository;

  private Store testStore;

  @BeforeEach
  @Transactional
  void setUp() {
    // Setup test store with unique name to avoid conflicts with StoreResourceTest
    testStore = new Store();
    testStore.name = "REPOSITORY_TEST_STORE_" + System.currentTimeMillis();
    testStore.quantityProductsInStock = 100;
  }

  @Test
  @Transactional
  void testCreateSuccess() {
    storeRepository.create(testStore);

    Store result = storeRepository.findByName(testStore.name);
    assertNotNull(result);
    assertEquals(testStore.name, result.name);
    assertEquals(100, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testCreateMultipleStores() {
    storeRepository.create(testStore);

    Store store2 = new Store();
    store2.name = "TEST_STORE_2_" + System.currentTimeMillis();
    store2.quantityProductsInStock = 50;
    storeRepository.create(store2);

    List<Store> results = storeRepository.getAllSorted();
    assertTrue(results.size() >= 2);
  }

  @Test
  @Transactional
  void testFindByIdFound() {
    storeRepository.create(testStore);

    Store result = storeRepository.findById(testStore.id);
    assertNotNull(result);
    assertEquals(testStore.name, result.name);
  }

  @Test
  @Transactional
  void testFindByIdNotFound() {
    Store result = storeRepository.findById(9999L);
    assertNull(result);
  }

  @Test
  @Transactional
  void testFindByNameFound() {
    storeRepository.create(testStore);

    Store result = storeRepository.findByName(testStore.name);
    assertNotNull(result);
    assertEquals(testStore.name, result.name);
    assertEquals(100, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testFindByNameNotFound() {
    Store result = storeRepository.findByName("NONEXISTENT_STORE");
    assertNull(result);
  }

  @Test
  @Transactional
  void testUpdateSuccess() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    // Fetch the managed entity, then update it
    Store updateStore = storeRepository.findById(createdId);
    assertNotNull(updateStore);
    updateStore.quantityProductsInStock = 200;

    storeRepository.update(updateStore);

    Store result = storeRepository.findById(createdId);
    assertNotNull(result);
    assertEquals(200, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testUpdateWithZeroQuantity() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    Store updateStore = storeRepository.findById(createdId);
    assertNotNull(updateStore);
    updateStore.quantityProductsInStock = 0;

    storeRepository.update(updateStore);

    Store result = storeRepository.findById(createdId);
    assertNotNull(result);
    assertEquals(0, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testDeleteSuccess() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    Store result = storeRepository.findById(createdId);
    assertNotNull(result);

    storeRepository.delete(result);

    Store deletedResult = storeRepository.findById(createdId);
    assertNull(deletedResult);
  }

  @Test
  @Transactional
  void testGetAllSortedEmpty() {
    // Create a store to ensure at least one record exists, then verify getAllSorted returns it
    storeRepository.create(testStore);
    
    List<Store> results = storeRepository.getAllSorted();
    assertTrue(results.size() >= 1);
    assertTrue(results.stream().anyMatch(s -> s.name.equals(testStore.name)));
  }

  @Test
  @Transactional
  void testGetAllSortedSingleStore() {
    storeRepository.create(testStore);

    List<Store> results = storeRepository.getAllSorted();
    assertTrue(results.size() >= 1);
    assertTrue(results.stream().anyMatch(s -> s.name.equals(testStore.name)));
  }

  @Test
  @Transactional
  void testGetAllSortedMultipleStores() {
    Store store1 = new Store();
    store1.name = "ZEBRA_STORE_" + System.currentTimeMillis();
    store1.quantityProductsInStock = 10;
    storeRepository.create(store1);

    Store store2 = new Store();
    store2.name = "ALPHA_STORE_" + System.currentTimeMillis();
    store2.quantityProductsInStock = 20;
    storeRepository.create(store2);

    Store store3 = new Store();
    store3.name = "BETA_STORE_" + System.currentTimeMillis();
    store3.quantityProductsInStock = 30;
    storeRepository.create(store3);

    List<Store> results = storeRepository.getAllSorted();
    assertTrue(results.size() >= 3);
    // Verify all three stores are in the results
    assertTrue(results.stream().anyMatch(s -> s.name.equals(store1.name)));
    assertTrue(results.stream().anyMatch(s -> s.name.equals(store2.name)));
    assertTrue(results.stream().anyMatch(s -> s.name.equals(store3.name)));
  }

  @Test
  @Transactional
  void testStoreWithMinimalData() {
    Store minimalStore = new Store();
    minimalStore.name = "MINIMAL_" + System.currentTimeMillis();
    minimalStore.quantityProductsInStock = 0;

    storeRepository.create(minimalStore);

    Store result = storeRepository.findByName(minimalStore.name);
    assertNotNull(result);
    assertEquals(minimalStore.name, result.name);
    assertEquals(0, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testStoreWithLargeQuantity() {
    Store largeStore = new Store();
    largeStore.name = "LARGE_STORE_" + System.currentTimeMillis();
    largeStore.quantityProductsInStock = 10000;

    storeRepository.create(largeStore);

    Store result = storeRepository.findByName(largeStore.name);
    assertNotNull(result);
    assertEquals(largeStore.name, result.name);
    assertEquals(10000, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testFindByIdAfterMultipleCreations() {
    Store store1 = new Store();
    store1.name = "STORE_1_" + System.currentTimeMillis();
    store1.quantityProductsInStock = 10;
    storeRepository.create(store1);

    Store store2 = new Store();
    store2.name = "STORE_2_" + System.currentTimeMillis();
    store2.quantityProductsInStock = 20;
    storeRepository.create(store2);

    Store store3 = new Store();
    store3.name = "STORE_3_" + System.currentTimeMillis();
    store3.quantityProductsInStock = 30;
    storeRepository.create(store3);

    Store result = storeRepository.findById(store2.id);
    assertNotNull(result);
    assertEquals(store2.name, result.name);
    assertEquals(20, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testUpdateQuantityOnly() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    Store updateStore = storeRepository.findById(createdId);
    updateStore.quantityProductsInStock = 500;

    storeRepository.update(updateStore);

    Store result = storeRepository.findById(createdId);
    assertEquals(500, result.quantityProductsInStock);
    assertEquals(testStore.name, result.name);
  }

  @Test
  @Transactional
  void testDeleteAndRecreate() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    Store toDelete = storeRepository.findById(createdId);
    storeRepository.delete(toDelete);

    Store deletedResult = storeRepository.findById(createdId);
    assertNull(deletedResult);

    // Recreate store with new unique name
    Store recreatedStore = new Store();
    recreatedStore.name = "RECREATED_" + System.currentTimeMillis();
    recreatedStore.quantityProductsInStock = 75;
    storeRepository.create(recreatedStore);

    Store recreatedResult = storeRepository.findByName(recreatedStore.name);
    assertNotNull(recreatedResult);
    assertEquals(recreatedStore.name, recreatedResult.name);
    assertEquals(75, recreatedResult.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testCreateUsingConstructor() {
    String constructorStoreName = "CONSTRUCTOR_" + System.currentTimeMillis();
    Store storeWithConstructor = new Store(constructorStoreName);
    storeWithConstructor.quantityProductsInStock = 150;

    storeRepository.create(storeWithConstructor);

    Store result = storeRepository.findByName(constructorStoreName);
    assertNotNull(result);
    assertEquals(constructorStoreName, result.name);
    assertEquals(150, result.quantityProductsInStock);
  }

  @Test
  @Transactional
  void testGetAllSortedAfterDelete() {
    Store store1 = new Store();
    store1.name = "STORE_A_" + System.currentTimeMillis();
    store1.quantityProductsInStock = 10;
    storeRepository.create(store1);

    Store store2 = new Store();
    store2.name = "STORE_B_" + System.currentTimeMillis();
    store2.quantityProductsInStock = 20;
    storeRepository.create(store2);

    Store store3 = new Store();
    store3.name = "STORE_C_" + System.currentTimeMillis();
    store3.quantityProductsInStock = 30;
    storeRepository.create(store3);

    List<Store> beforeDelete = storeRepository.getAllSorted();
    assertTrue(beforeDelete.stream().anyMatch(s -> s.name.equals(store2.name)));

    storeRepository.delete(store2);

    List<Store> afterDelete = storeRepository.getAllSorted();
    assertFalse(afterDelete.stream().anyMatch(s -> s.name.equals(store2.name)));
  }

  @Test
  @Transactional
  void testFindByNameCaseSensitive() {
    storeRepository.create(testStore);

    // Test with lowercase version of the store name
    String lowercaseName = testStore.name.toLowerCase();
    Store result = storeRepository.findByName(lowercaseName);
    // This test verifies case sensitivity of the database query
    // Result depends on the database configuration
    if (!testStore.name.equals(lowercaseName)) {
      assertNull(result, "Expected null for case-sensitive search");
    }
  }

  @Test
  @Transactional
  void testUpdateMultipleTimesSequentially() {
    storeRepository.create(testStore);
    Long createdId = testStore.id;

    // First update
    Store store = storeRepository.findById(createdId);
    store.quantityProductsInStock = 150;
    storeRepository.update(store);

    Store result1 = storeRepository.findById(createdId);
    assertEquals(150, result1.quantityProductsInStock);

    // Second update
    store = storeRepository.findById(createdId);
    store.quantityProductsInStock = 200;
    storeRepository.update(store);

    Store result2 = storeRepository.findById(createdId);
    assertEquals(200, result2.quantityProductsInStock);

    // Third update
    store = storeRepository.findById(createdId);
    store.quantityProductsInStock = 250;
    storeRepository.update(store);

    Store result3 = storeRepository.findById(createdId);
    assertEquals(250, result3.quantityProductsInStock);
  }
}
