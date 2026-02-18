package com.fulfilment.application.monolith.products;

import static org.junit.jupiter.api.Assertions.*;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

@QuarkusTest
class ProductRepositoryTest {

  @Inject private ProductRepository productRepository;

  private Product testProduct;

  @BeforeEach
  @Transactional
  void setUp() {
    // Clear all test products before each test
    productRepository.deleteAll();

    // Setup test product
    testProduct = new Product();
    testProduct.name = "TEST_PRODUCT";
    testProduct.description = "Test Description";
    testProduct.price = BigDecimal.valueOf(99.99);
    testProduct.stock = 50;
  }

  @Test
  @Transactional
  void testCreateSuccess() {
    productRepository.create(testProduct);

    Product result = productRepository.findByName("TEST_PRODUCT");
    assertNotNull(result);
    assertEquals("TEST_PRODUCT", result.name);
    assertEquals("Test Description", result.description);
    assertEquals(BigDecimal.valueOf(99.99), result.price);
    assertEquals(50, result.stock);
  }

  @Test
  @Transactional
  void testCreateMultipleProducts() {
    productRepository.create(testProduct);

    Product product2 = new Product();
    product2.name = "TEST_PRODUCT_2";
    product2.description = "Test Description 2";
    product2.price = BigDecimal.valueOf(49.99);
    product2.stock = 25;
    productRepository.create(product2);

    List<Product> results = productRepository.getAllSorted();
    assertEquals(2, results.size());
  }

  @Test
  @Transactional
  void testFindByIdFound() {
    productRepository.create(testProduct);

    Product result = productRepository.findById(testProduct.id);
    assertNotNull(result);
    assertEquals("TEST_PRODUCT", result.name);
  }

  @Test
  @Transactional
  void testFindByIdNotFound() {
    Product result = productRepository.findById(9999L);
    assertNull(result);
  }

  @Test
  @Transactional
  void testFindByNameFound() {
    productRepository.create(testProduct);

    Product result = productRepository.findByName("TEST_PRODUCT");
    assertNotNull(result);
    assertEquals("TEST_PRODUCT", result.name);
    assertEquals("Test Description", result.description);
  }

  @Test
  @Transactional
  void testFindByNameNotFound() {
    Product result = productRepository.findByName("NONEXISTENT_PRODUCT");
    assertNull(result);
  }

  @Test
  @Transactional
  void testUpdateSuccess() {
    productRepository.create(testProduct);
    Long createdId = testProduct.id;

    // Fetch the managed entity, then update it
    Product updateProduct = productRepository.findById(createdId);
    assertNotNull(updateProduct);
    updateProduct.description = "Updated Description";
    updateProduct.price = BigDecimal.valueOf(149.99);
    updateProduct.stock = 100;

    productRepository.update(updateProduct);

    Product result = productRepository.findById(createdId);
    assertNotNull(result);
    assertEquals("Updated Description", result.description);
    assertEquals(BigDecimal.valueOf(149.99), result.price);
    assertEquals(100, result.stock);
  }

  @Test
  @Transactional
  void testUpdateWithNullPrice() {
    productRepository.create(testProduct);
    Long createdId = testProduct.id;

    // Fetch the managed entity, then update it
    Product updateProduct = productRepository.findById(createdId);
    assertNotNull(updateProduct);
    updateProduct.description = "Updated";
    updateProduct.price = null;
    updateProduct.stock = 75;

    productRepository.update(updateProduct);

    Product result = productRepository.findById(createdId);
    assertNotNull(result);
    assertNull(result.price);
    assertEquals(75, result.stock);
  }

  @Test
  @Transactional
  void testDeleteSuccess() {
    productRepository.create(testProduct);
    Long createdId = testProduct.id;

    Product result = productRepository.findById(createdId);
    assertNotNull(result);

    productRepository.delete(result);

    Product deletedResult = productRepository.findById(createdId);
    assertNull(deletedResult);
  }

  @Test
  @Transactional
  void testGetAllSortedEmpty() {
    List<Product> results = productRepository.getAllSorted();
    assertTrue(results.isEmpty());
  }

  @Test
  @Transactional
  void testGetAllSortedSingleProduct() {
    productRepository.create(testProduct);

    List<Product> results = productRepository.getAllSorted();
    assertEquals(1, results.size());
    assertEquals("TEST_PRODUCT", results.get(0).name);
  }

  @Test
  @Transactional
  void testGetAllSortedMultipleProducts() {
    Product product1 = new Product();
    product1.name = "ZEBRA_PRODUCT";
    product1.stock = 10;
    productRepository.create(product1);

    Product product2 = new Product();
    product2.name = "ALPHA_PRODUCT";
    product2.stock = 20;
    productRepository.create(product2);

    Product product3 = new Product();
    product3.name = "BETA_PRODUCT";
    product3.stock = 30;
    productRepository.create(product3);

    List<Product> results = productRepository.getAllSorted();
    assertEquals(3, results.size());
    // Verify sorted by name
    assertEquals("ALPHA_PRODUCT", results.get(0).name);
    assertEquals("BETA_PRODUCT", results.get(1).name);
    assertEquals("ZEBRA_PRODUCT", results.get(2).name);
  }

  @Test
  @Transactional
  void testProductWithMinimalData() {
    Product minimalProduct = new Product();
    minimalProduct.name = "MINIMAL";
    minimalProduct.stock = 0;

    productRepository.create(minimalProduct);

    Product result = productRepository.findByName("MINIMAL");
    assertNotNull(result);
    assertEquals("MINIMAL", result.name);
    assertEquals(0, result.stock);
    assertNull(result.description);
    assertNull(result.price);
  }

  @Test
  @Transactional
  void testProductWithAllDataFilled() {
    Product fullProduct = new Product();
    fullProduct.name = "FULL_PRODUCT";
    fullProduct.description = "Complete product description";
    fullProduct.price = BigDecimal.valueOf(999.99);
    fullProduct.stock = 1000;

    productRepository.create(fullProduct);

    Product result = productRepository.findByName("FULL_PRODUCT");
    assertNotNull(result);
    assertEquals("FULL_PRODUCT", result.name);
    assertEquals("Complete product description", result.description);
    assertEquals(BigDecimal.valueOf(999.99), result.price);
    assertEquals(1000, result.stock);
  }

  @Test
  @Transactional
  void testFindByIdAfterMultipleCreations() {
    Product product1 = new Product();
    product1.name = "PRODUCT_1";
    product1.stock = 10;
    productRepository.create(product1);

    Product product2 = new Product();
    product2.name = "PRODUCT_2";
    product2.stock = 20;
    productRepository.create(product2);

    Product product3 = new Product();
    product3.name = "PRODUCT_3";
    product3.stock = 30;
    productRepository.create(product3);

    Product result = productRepository.findById(product2.id);
    assertNotNull(result);
    assertEquals("PRODUCT_2", result.name);
    assertEquals(20, result.stock);
  }

  @Test
  @Transactional
  void testUpdateStockOnly() {
    productRepository.create(testProduct);
    Long createdId = testProduct.id;

    Product updateProduct = productRepository.findById(createdId);
    updateProduct.stock = 200;

    productRepository.update(updateProduct);

    Product result = productRepository.findById(createdId);
    assertEquals(200, result.stock);
    assertEquals("Test Description", result.description);
  }

  @Test
  @Transactional
  void testDeleteAndRecreate() {
    productRepository.create(testProduct);
    Long createdId = testProduct.id;

    Product toDelete = productRepository.findById(createdId);
    productRepository.delete(toDelete);

    Product deletedResult = productRepository.findById(createdId);
    assertNull(deletedResult);

    // Recreate product with same name
    Product recreatedProduct = new Product();
    recreatedProduct.name = "TEST_PRODUCT";
    recreatedProduct.stock = 100;
    productRepository.create(recreatedProduct);

    Product recreatedResult = productRepository.findByName("TEST_PRODUCT");
    assertNotNull(recreatedResult);
    assertEquals("TEST_PRODUCT", recreatedResult.name);
    assertEquals(100, recreatedResult.stock);
  }
}
