package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

@QuarkusTest
class WarehouseRepositoryTest {

  @Inject private WarehouseRepository warehouseRepository;

  private Warehouse testWarehouse;

  @BeforeEach
  @Transactional
  void setUp() {
    // Clear all warehouses before each test
    warehouseRepository.deleteAll();

    // Setup test domain object
    testWarehouse = new Warehouse();
    testWarehouse.businessUnitCode = "MWH.TEST.001";
    testWarehouse.location = "AMSTERDAM";
    testWarehouse.capacity = 100;
    testWarehouse.stock = 50;
    testWarehouse.creationAt = ZonedDateTime.now();
    testWarehouse.archivedAt = null;
  }

  @Test
  @Transactional
  void testCreateSuccess() {
    warehouseRepository.create(testWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");
    assertNotNull(result);
    assertEquals("MWH.TEST.001", result.businessUnitCode);
  }

  @Test
  @Transactional
  void testCreateWithNullWarehouse() {
    Warehouse nullWarehouse = new Warehouse();
    nullWarehouse.businessUnitCode = "MWH.NULL";
    nullWarehouse.location = null;
    nullWarehouse.capacity = null;
    nullWarehouse.stock = null;

    warehouseRepository.create(nullWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.NULL");
    assertNotNull(result);
  }

  @Test
  @Transactional
  void testUpdateExistingWarehouse() {
    warehouseRepository.create(testWarehouse);

    Warehouse updateWarehouse = new Warehouse();
    updateWarehouse.businessUnitCode = "MWH.TEST.001";
    updateWarehouse.location = "ROTTERDAM";
    updateWarehouse.capacity = 200;
    updateWarehouse.stock = 75;
    updateWarehouse.archivedAt = null;

    warehouseRepository.update(updateWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");
    assertNotNull(result);
    assertEquals("ROTTERDAM", result.location);
    assertEquals(200, result.capacity);
    assertEquals(75, result.stock);
  }

  @Test
  @Transactional
  void testUpdateNonExistingWarehouse() {
    Warehouse updateWarehouse = new Warehouse();
    updateWarehouse.businessUnitCode = "MWH.NONEXISTENT";
    updateWarehouse.location = "ROTTERDAM";
    updateWarehouse.capacity = 200;
    updateWarehouse.stock = 75;

    // Should not throw exception
    warehouseRepository.update(updateWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.NONEXISTENT");
    assertNull(result);
  }

  @Test
  @Transactional
  void testUpdateWarehouseWithArchivedAt() {
    warehouseRepository.create(testWarehouse);

    Warehouse updateWarehouse = new Warehouse();
    updateWarehouse.businessUnitCode = "MWH.TEST.001";
    updateWarehouse.location = "ZWOLLE";
    updateWarehouse.capacity = 150;
    updateWarehouse.stock = 60;
    updateWarehouse.archivedAt = ZonedDateTime.now();

    warehouseRepository.update(updateWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");
    assertNotNull(result);
    assertNotNull(result.archivedAt);
  }

  @Test
  @Transactional
  void testUpdateArchivedWarehouse_doesNotUpdate() {
    // Create an archived warehouse
    Warehouse archivedWarehouse = new Warehouse();
    archivedWarehouse.businessUnitCode = "MWH.TEST.ARCHIVED";
    archivedWarehouse.location = "AMSTERDAM";
    archivedWarehouse.capacity = 100;
    archivedWarehouse.stock = 50;
    archivedWarehouse.creationAt = ZonedDateTime.now();
    archivedWarehouse.archivedAt = ZonedDateTime.now();
    warehouseRepository.create(archivedWarehouse);

    // Try to update the archived warehouse
    Warehouse updateWarehouse = new Warehouse();
    updateWarehouse.businessUnitCode = "MWH.TEST.ARCHIVED";
    updateWarehouse.location = "ROTTERDAM";
    updateWarehouse.capacity = 200;
    updateWarehouse.stock = 75;

    warehouseRepository.update(updateWarehouse);

    // Verify it was NOT updated
    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.ARCHIVED");
    assertNotNull(result);
    assertEquals("AMSTERDAM", result.location);  // Should still be the original location
    assertEquals(100, result.capacity);           // Should still be the original capacity
    assertEquals(50, result.stock);               // Should still be the original stock
    assertNotNull(result.archivedAt);
  }

  @Test
  @Transactional
  void testRemoveExistingWarehouse() {
    warehouseRepository.create(testWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");
    assertNotNull(result);

    warehouseRepository.remove(testWarehouse);

    Warehouse removedResult = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");
    assertNull(removedResult);
  }

  @Test
  @Transactional
  void testRemoveNonExistingWarehouse() {
    Warehouse nonExistentWarehouse = new Warehouse();
    nonExistentWarehouse.businessUnitCode = "MWH.NONEXISTENT";

    // Should not throw exception
    warehouseRepository.remove(nonExistentWarehouse);
  }

  @Test
  @Transactional
  void testFindByBusinessUnitCodeFound() {
    warehouseRepository.create(testWarehouse);

    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.TEST.001");

    assertNotNull(result);
    assertEquals("MWH.TEST.001", result.businessUnitCode);
    assertEquals("AMSTERDAM", result.location);
  }

  @Test
  @Transactional
  void testFindByBusinessUnitCodeNotFound() {
    Warehouse result = warehouseRepository.findByBusinessUnitCode("MWH.NONEXISTENT");

    assertNull(result);
  }

  @Test
  @Transactional
  void testFindAllByLocationFound() {
    warehouseRepository.create(testWarehouse);

    List<Warehouse> result = warehouseRepository.findAllByLocation("AMSTERDAM");

    assertEquals(1, result.size());
    assertEquals("AMSTERDAM", result.get(0).location);
  }

  @Test
  @Transactional
  void testFindAllByLocationEmpty() {
    List<Warehouse> result = warehouseRepository.findAllByLocation("NONEXISTENT");

    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testFindAllByLocationMultiple() {
    warehouseRepository.create(testWarehouse);

    Warehouse warehouse2 = new Warehouse();
    warehouse2.businessUnitCode = "MWH.TEST.002";
    warehouse2.location = "AMSTERDAM";
    warehouse2.capacity = 150;
    warehouse2.stock = 80;
    warehouseRepository.create(warehouse2);

    List<Warehouse> result = warehouseRepository.findAllByLocation("AMSTERDAM");

    assertEquals(2, result.size());
  }

  @Test
  @Transactional
  void testGetAllWarehousesFound() {
    warehouseRepository.create(testWarehouse);

    List<Warehouse> result = warehouseRepository.getAllWarehouses();

    assertEquals(1, result.size());
    assertEquals("MWH.TEST.001", result.get(0).businessUnitCode);
  }

  @Test
  @Transactional
  void testGetAllWarehousesEmpty() {
    List<Warehouse> result = warehouseRepository.getAllWarehouses();

    assertTrue(result.isEmpty());
  }

  @Test
  @Transactional
  void testGetAllWarehousesMultiple() {
    warehouseRepository.create(testWarehouse);

    Warehouse warehouse2 = new Warehouse();
    warehouse2.businessUnitCode = "MWH.TEST.002";
    warehouse2.location = "ROTTERDAM";
    warehouse2.capacity = 200;
    warehouse2.stock = 100;
    warehouseRepository.create(warehouse2);

    List<Warehouse> result = warehouseRepository.getAllWarehouses();

    assertEquals(2, result.size());
  }

  @Test
  @Transactional
  void testGetAllWarehousesExcludesArchived() {
    warehouseRepository.create(testWarehouse);

    Warehouse archivedWarehouse = new Warehouse();
    archivedWarehouse.businessUnitCode = "MWH.TEST.003";
    archivedWarehouse.location = "ARCHIVED";
    archivedWarehouse.capacity = 50;
    archivedWarehouse.stock = 10;
    archivedWarehouse.archivedAt = ZonedDateTime.now();
    warehouseRepository.create(archivedWarehouse);

    List<Warehouse> result = warehouseRepository.getAllWarehouses();

    assertEquals(1, result.size());
    assertEquals("MWH.TEST.001", result.get(0).businessUnitCode);
  }

  @Test
  @Transactional
  void testFindAllByLocationExcludesArchived() {
    warehouseRepository.create(testWarehouse);

    Warehouse archivedWarehouse = new Warehouse();
    archivedWarehouse.businessUnitCode = "MWH.TEST.003";
    archivedWarehouse.location = "AMSTERDAM";
    archivedWarehouse.capacity = 50;
    archivedWarehouse.stock = 10;
    archivedWarehouse.archivedAt = ZonedDateTime.now();
    warehouseRepository.create(archivedWarehouse);

    List<Warehouse> result = warehouseRepository.findAllByLocation("AMSTERDAM");

    assertEquals(1, result.size());
    assertEquals("MWH.TEST.001", result.get(0).businessUnitCode);
  }
}
