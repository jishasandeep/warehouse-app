package com.fulfilment.application.monolith.associations.adapters.database;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

@QuarkusTest
class StoreFulfillmentRepositoryTest {

  @Inject private StoreFulfillmentRepository repository;

  private StoreFulfillment testFulfillment;

  @BeforeEach
  @Transactional
  void setUp() {
    // Clear all fulfillments before each test
    List<StoreFulfillment> all = repository.findAll();
    for (StoreFulfillment sf : all) {
      repository.delete(sf.id);
    }

    // Setup test fulfillment
    testFulfillment = new StoreFulfillment();
    testFulfillment.storeId = 1L;
    testFulfillment.productId = 100L;
    testFulfillment.warehouseBusinessUnitCode = "WH001";
  }

  @Test
  @Transactional
  void testSaveSuccess() {
    StoreFulfillment saved = repository.save(testFulfillment);

    assertNotNull(saved);
    assertNotNull(saved.id);
    assertEquals(1L, saved.storeId);
    assertEquals(100L, saved.productId);
    assertEquals("WH001", saved.warehouseBusinessUnitCode);
  }

  @Test
  @Transactional
  void testSaveAndRetrieve() {
    StoreFulfillment saved = repository.save(testFulfillment);
    Long savedId = saved.id;

    StoreFulfillment retrieved = repository.findAll().stream()
        .filter(sf -> sf.id.equals(savedId))
        .findFirst()
        .orElse(null);

    assertNotNull(retrieved);
    assertEquals(1L, retrieved.storeId);
    assertEquals(100L, retrieved.productId);
    assertEquals("WH001", retrieved.warehouseBusinessUnitCode);
  }

  @Test
  @Transactional
  void testDeleteSuccess() {
    StoreFulfillment saved = repository.save(testFulfillment);
    Long savedId = saved.id;

    repository.delete(savedId);

    List<StoreFulfillment> all = repository.findAll();
    assertFalse(all.stream().anyMatch(sf -> sf.id.equals(savedId)));
  }

  @Test
  @Transactional
  void testDeleteNonExistent() {
    // Should not throw exception when deleting non-existent record
    repository.delete(9999L);
  }

  @Test
  @Transactional
  void testFindAllEmpty() {
    List<StoreFulfillment> result = repository.findAll();
    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindAllSingle() {
    repository.save(testFulfillment);

    List<StoreFulfillment> result = repository.findAll();
    assertEquals(1, result.size());
  }

  @Test
  @Transactional
  void testFindAllMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 101L;
    fulfillment2.warehouseBusinessUnitCode = "WH002";
    repository.save(fulfillment2);

    StoreFulfillment fulfillment3 = new StoreFulfillment();
    fulfillment3.storeId = 2L;
    fulfillment3.productId = 100L;
    fulfillment3.warehouseBusinessUnitCode = "WH001";
    repository.save(fulfillment3);

    List<StoreFulfillment> result = repository.findAll();
    assertEquals(3, result.size());
  }

  @Test
  @Transactional
  void testFindByStoreIdFound() {
    repository.save(testFulfillment);

    List<StoreFulfillment> result = repository.findByStoreId(1L);
    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).storeId);
  }

  @Test
  @Transactional
  void testFindByStoreIdNotFound() {
    List<StoreFulfillment> result = repository.findByStoreId(9999L);
    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindByStoreIdMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 101L;
    fulfillment2.warehouseBusinessUnitCode = "WH002";
    repository.save(fulfillment2);

    List<StoreFulfillment> result = repository.findByStoreId(1L);
    assertEquals(2, result.size());
    assertTrue(result.stream().allMatch(sf -> sf.storeId.equals(1L)));
  }

  @Test
  @Transactional
  void testFindByProductIdFound() {
    repository.save(testFulfillment);

    List<StoreFulfillment> result = repository.findByProductId(100L);
    assertEquals(1, result.size());
    assertEquals(100L, result.get(0).productId);
  }

  @Test
  @Transactional
  void testFindByProductIdNotFound() {
    List<StoreFulfillment> result = repository.findByProductId(9999L);
    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindByProductIdMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 2L;
    fulfillment2.productId = 100L;
    fulfillment2.warehouseBusinessUnitCode = "WH002";
    repository.save(fulfillment2);

    List<StoreFulfillment> result = repository.findByProductId(100L);
    assertEquals(2, result.size());
    assertTrue(result.stream().allMatch(sf -> sf.productId.equals(100L)));
  }

  @Test
  @Transactional
  void testFindByWarehouseCodeFound() {
    repository.save(testFulfillment);

    List<StoreFulfillment> result = repository.findByWarehouseBusinessUnitCode("WH001");
    assertEquals(1, result.size());
    assertEquals("WH001", result.get(0).warehouseBusinessUnitCode);
  }

  @Test
  @Transactional
  void testFindByWarehouseCodeNotFound() {
    List<StoreFulfillment> result = repository.findByWarehouseBusinessUnitCode("NONEXISTENT");
    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindByWarehouseCodeMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 2L;
    fulfillment2.productId = 101L;
    fulfillment2.warehouseBusinessUnitCode = "WH001";
    repository.save(fulfillment2);

    List<StoreFulfillment> result = repository.findByWarehouseBusinessUnitCode("WH001");
    assertEquals(2, result.size());
    assertTrue(result.stream().allMatch(sf -> sf.warehouseBusinessUnitCode.equals("WH001")));
  }

  @Test
  @Transactional
  void testFindByStoreIdAndProductIdFound() {
    repository.save(testFulfillment);

    List<StoreFulfillment> result = repository.findByStoreIdAndProductId(1L, 100L);
    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).storeId);
    assertEquals(100L, result.get(0).productId);
  }

  @Test
  @Transactional
  void testFindByStoreIdAndProductIdNotFound() {
    List<StoreFulfillment> result = repository.findByStoreIdAndProductId(9999L, 9999L);
    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindByStoreIdAndProductIdMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 100L;
    fulfillment2.warehouseBusinessUnitCode = "WH002";
    repository.save(fulfillment2);

    List<StoreFulfillment> result = repository.findByStoreIdAndProductId(1L, 100L);
    assertEquals(2, result.size());
    assertTrue(result.stream().allMatch(sf -> sf.storeId.equals(1L) && sf.productId.equals(100L)));
  }

  @Test
  @Transactional
  void testCountByStoreIdZero() {
    long count = repository.countByStoreId(1L);
    assertEquals(0, count);
  }

  @Test
  @Transactional
  void testCountByStoreIdOne() {
    repository.save(testFulfillment);

    long count = repository.countByStoreId(1L);
    assertEquals(1, count);
  }

  @Test
  @Transactional
  void testCountByStoreIdMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 101L;
    fulfillment2.warehouseBusinessUnitCode = "WH002";
    repository.save(fulfillment2);

    long count = repository.countByStoreId(1L);
    assertEquals(2, count);
  }

  @Test
  @Transactional
  void testCountByWarehouseCodeZero() {
    long count = repository.countByWarehouseBusinessUnitCode("WH001");
    assertEquals(0, count);
  }

  @Test
  @Transactional
  void testCountByWarehouseCodeOne() {
    repository.save(testFulfillment);

    long count = repository.countByWarehouseBusinessUnitCode("WH001");
    assertEquals(1, count);
  }

  @Test
  @Transactional
  void testCountByWarehouseCodeMultiple() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 2L;
    fulfillment2.productId = 101L;
    fulfillment2.warehouseBusinessUnitCode = "WH001";
    repository.save(fulfillment2);

    long count = repository.countByWarehouseBusinessUnitCode("WH001");
    assertEquals(2, count);
  }

  @Test
  @Transactional
  void testCountDistinctProductsByWarehouseZero() {
    long count = repository.countDistinctProductsByWarehouseBusinessUnitCode("WH001");
    assertEquals(0, count);
  }

  @Test
  @Transactional
  void testCountDistinctProductsByWarehouseOne() {
    repository.save(testFulfillment);

    long count = repository.countDistinctProductsByWarehouseBusinessUnitCode("WH001");
    assertEquals(1, count);
  }

  @Test
  @Transactional
  void testCountDistinctProductsByWarehouseMultipleSameProduct() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 2L;
    fulfillment2.productId = 100L; // Same product
    fulfillment2.warehouseBusinessUnitCode = "WH001";
    repository.save(fulfillment2);

    long count = repository.countDistinctProductsByWarehouseBusinessUnitCode("WH001");
    assertEquals(1, count); // Only 1 distinct product
  }

  @Test
  @Transactional
  void testCountDistinctProductsByWarehouseMultipleDifferentProducts() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 2L;
    fulfillment2.productId = 101L; // Different product
    fulfillment2.warehouseBusinessUnitCode = "WH001";
    repository.save(fulfillment2);

    long count = repository.countDistinctProductsByWarehouseBusinessUnitCode("WH001");
    assertEquals(2, count); // 2 distinct products
  }

  @Test
  @Transactional
  void testCountDistinctWarehousesByStoreAndProductZero() {
    long count = repository.countDistinctWarehousesByStoreIdAndProductId(1L, 100L);
    assertEquals(0, count);
  }

  @Test
  @Transactional
  void testCountDistinctWarehousesByStoreAndProductOne() {
    repository.save(testFulfillment);

    long count = repository.countDistinctWarehousesByStoreIdAndProductId(1L, 100L);
    assertEquals(1, count);
  }

  @Test
  @Transactional
  void testCountDistinctWarehousesByStoreAndProductMultipleSameWarehouse() {
    repository.save(testFulfillment);

    // Save another fulfillment with same store and warehouse but different product
    // to verify multiple entries with the same warehouse are counted as 1 distinct warehouse
    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 101L; // Different product
    fulfillment2.warehouseBusinessUnitCode = "WH001"; // Same warehouse
    repository.save(fulfillment2);

    // Count distinct warehouses for store 1, product 100
    long count = repository.countDistinctWarehousesByStoreIdAndProductId(1L, 100L);
    assertEquals(1, count); // Only 1 distinct warehouse for this store-product combo
  }

  @Test
  @Transactional
  void testCountDistinctWarehousesByStoreAndProductMultipleDifferentWarehouses() {
    repository.save(testFulfillment);

    StoreFulfillment fulfillment2 = new StoreFulfillment();
    fulfillment2.storeId = 1L;
    fulfillment2.productId = 100L;
    fulfillment2.warehouseBusinessUnitCode = "WH002"; // Different warehouse
    repository.save(fulfillment2);

    long count = repository.countDistinctWarehousesByStoreIdAndProductId(1L, 100L);
    assertEquals(2, count); // 2 distinct warehouses
  }

  @Test
  @Transactional
  void testSaveMultipleAndFindAll() {
    StoreFulfillment f1 = new StoreFulfillment();
    f1.storeId = 1L;
    f1.productId = 100L;
    f1.warehouseBusinessUnitCode = "WH001";
    repository.save(f1);

    StoreFulfillment f2 = new StoreFulfillment();
    f2.storeId = 1L;
    f2.productId = 101L;
    f2.warehouseBusinessUnitCode = "WH002";
    repository.save(f2);

    StoreFulfillment f3 = new StoreFulfillment();
    f3.storeId = 2L;
    f3.productId = 100L;
    f3.warehouseBusinessUnitCode = "WH001";
    repository.save(f3);

    List<StoreFulfillment> all = repository.findAll();
    assertEquals(3, all.size());
  }

  @Test
  @Transactional
  void testDeleteAndVerify() {
    StoreFulfillment saved = repository.save(testFulfillment);
    Long savedId = saved.id;

    List<StoreFulfillment> beforeDelete = repository.findAll();
    assertEquals(1, beforeDelete.size());

    repository.delete(savedId);

    List<StoreFulfillment> afterDelete = repository.findAll();
    assertEquals(0, afterDelete.size());
  }
}
