package com.fulfilment.application.monolith.associations.domain.services;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxProductsPerWarehouseException;
import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerProductPerStoreException;
import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerStoreException;
import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import com.fulfilment.application.monolith.associations.domain.ports.StoreFulfillmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StoreFulfillmentService Tests")
class StoreFulfillmentServiceTest {
    
    @Mock
    private StoreFulfillmentRepository repository;
    
    @InjectMocks
    private StoreFulfillmentService service;
    
    @Test
    @DisplayName("Should add fulfillment successfully when all constraints are satisfied")
    void shouldAddFulfillmentSuccessfully() throws Exception {
        // Given
        Long storeId = 1L;
        Long productId = 100L;
        String warehouseCode = "WH001";
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(0L);
        when(repository.findByStoreId(storeId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctProductsByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(0L);
        when(repository.findByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(new ArrayList<>());
        
        StoreFulfillment saved = new StoreFulfillment(storeId, productId, warehouseCode);
        saved.id = 1L;
        when(repository.save(any(StoreFulfillment.class))).thenReturn(saved);
        
        // When
        StoreFulfillment result = service.addFulfillment(storeId, productId, warehouseCode);
        
        // Then
        assertNotNull(result, "Result should not be null");
        assertEquals(1L, result.id, "ID should be set");
        assertEquals(storeId, result.storeId, "Store ID should match");
        assertEquals(productId, result.productId, "Product ID should match");
        assertEquals(warehouseCode, result.warehouseBusinessUnitCode, "Warehouse code should match");
        verify(repository).save(any(StoreFulfillment.class));
    }
    
    @Test
    @DisplayName("Should return existing fulfillment when already exists (idempotent)")
    void shouldReturnExistingFulfillmentWhenAlreadyExists() throws Exception {
        // Given
        Long storeId = 1L;
        Long productId = 100L;
        String warehouseCode = "WH001";
        
        StoreFulfillment existing = new StoreFulfillment(storeId, productId, warehouseCode);
        existing.id = 1L;
        
        when(repository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Arrays.asList(existing));
        
        // When
        StoreFulfillment result = service.addFulfillment(storeId, productId, warehouseCode);
        
        // Then
        assertEquals(existing, result);
        verify(repository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw exception when max warehouses per product per store exceeded (Constraint 1)")
    void shouldThrowExceptionWhenMaxWarehousesPerProductPerStoreExceeded() {
        // Given
        Long storeId = 1L;
        Long productId = 100L;
        String warehouseCode = "WH003";
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(2L);
        
        // When & Then
        MaxWarehousesPerProductPerStoreException exception = assertThrows(
                MaxWarehousesPerProductPerStoreException.class,
                () -> service.addFulfillment(storeId, productId, warehouseCode)
        );
        
        assertEquals(storeId, exception.getStoreId());
        assertEquals(productId, exception.getProductId());
        assertEquals(2, exception.getMaxAllowed());
        verify(repository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw exception when max warehouses per store exceeded (Constraint 2)")
    void shouldThrowExceptionWhenMaxWarehousesPerStoreExceeded() {
        // Given
        Long storeId = 1L;
        Long productId = 100L;
        String newWarehouseCode = "WH004";
        
        // Store already has 3 different warehouses
        List<StoreFulfillment> storeAssociations = Arrays.asList(
                createFulfillment(storeId, 101L, "WH001"),
                createFulfillment(storeId, 102L, "WH002"),
                createFulfillment(storeId, 103L, "WH003")
        );
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(0L);
        when(repository.findByStoreId(storeId)).thenReturn(storeAssociations);
        
        // When & Then
        MaxWarehousesPerStoreException exception = assertThrows(
                MaxWarehousesPerStoreException.class,
                () -> service.addFulfillment(storeId, productId, newWarehouseCode)
        );
        
        assertEquals(storeId, exception.getStoreId());
        assertEquals(3, exception.getCurrentCount());
        assertEquals(3, exception.getMaxAllowed());
        verify(repository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should allow adding product to existing warehouse in store (already in constraint limit)")
    void shouldAllowAddingProductToExistingWarehouseInStore() throws Exception {
        // Given
        Long storeId = 1L;
        Long productId = 100L;
        String warehouseCode = "WH001";
        
        // Store has 3 warehouses, but WH001 is already one of them
        List<StoreFulfillment> storeAssociations = Arrays.asList(
                createFulfillment(storeId, 101L, "WH001"),
                createFulfillment(storeId, 102L, "WH002"),
                createFulfillment(storeId, 103L, "WH003")
        );
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(0L);
        when(repository.findByStoreId(storeId)).thenReturn(storeAssociations);
        when(repository.countDistinctProductsByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(1L);
        when(repository.findByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(Arrays.asList(storeAssociations.get(0)));
        
        StoreFulfillment saved = new StoreFulfillment(storeId, productId, warehouseCode);
        saved.id = 5L;
        when(repository.save(any(StoreFulfillment.class))).thenReturn(saved);
        
        // When
        StoreFulfillment result = service.addFulfillment(storeId, productId, warehouseCode);
        
        // Then
        assertNotNull(result);
        verify(repository).save(any(StoreFulfillment.class));
    }
    
    @Test
    @DisplayName("Should throw exception when max products per warehouse exceeded (Constraint 3)")
    void shouldThrowExceptionWhenMaxProductsPerWarehouseExceeded() {
        // Given
        Long storeId = 1L;
        Long productId = 106L;
        String warehouseCode = "WH001";
        
        // Warehouse already has 5 different products
        List<StoreFulfillment> warehouseAssociations = Arrays.asList(
                createFulfillment(1L, 101L, warehouseCode),
                createFulfillment(1L, 102L, warehouseCode),
                createFulfillment(2L, 103L, warehouseCode),
                createFulfillment(2L, 104L, warehouseCode),
                createFulfillment(3L, 105L, warehouseCode)
        );
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(0L);
        when(repository.findByStoreId(storeId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctProductsByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(5L);
        when(repository.findByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(warehouseAssociations);
        
        // When & Then
        MaxProductsPerWarehouseException exception = assertThrows(
                MaxProductsPerWarehouseException.class,
                () -> service.addFulfillment(storeId, productId, warehouseCode)
        );
        
        assertEquals(warehouseCode, exception.getWarehouseBusinessUnitCode());
        assertEquals(5, exception.getCurrentCount());
        assertEquals(5, exception.getMaxAllowed());
        verify(repository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should allow adding when product already exists in warehouse (already in constraint limit)")
    void shouldAllowAddingWhenProductAlreadyExistsInWarehouse() throws Exception {
        // Given
        Long storeId = 1L;
        Long productId = 101L;
        String warehouseCode = "WH001";
        
        // Warehouse has 5 products, but productId 101 is already one of them
        List<StoreFulfillment> warehouseAssociations = Arrays.asList(
                createFulfillment(2L, 101L, warehouseCode),
                createFulfillment(1L, 102L, warehouseCode),
                createFulfillment(2L, 103L, warehouseCode),
                createFulfillment(2L, 104L, warehouseCode),
                createFulfillment(3L, 105L, warehouseCode)
        );
        
        when(repository.findByStoreIdAndProductId(storeId, productId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId)).thenReturn(0L);
        when(repository.findByStoreId(storeId)).thenReturn(new ArrayList<>());
        when(repository.countDistinctProductsByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(5L);
        when(repository.findByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(warehouseAssociations);
        
        StoreFulfillment saved = new StoreFulfillment(storeId, productId, warehouseCode);
        saved.id = 10L;
        when(repository.save(any(StoreFulfillment.class))).thenReturn(saved);
        
        // When
        StoreFulfillment result = service.addFulfillment(storeId, productId, warehouseCode);
        
        // Then
        assertNotNull(result);
        verify(repository).save(any(StoreFulfillment.class));
    }
    
    @Test
    @DisplayName("Should remove fulfillment by id")
    void shouldRemoveFulfillment() {
        // Given
        Long id = 1L;
        
        // When
        service.removeFulfillment(id);
        
        // Then
        verify(repository).delete(id);
    }
    
    @Test
    @DisplayName("Should retrieve all fulfillments")
    void shouldGetAllFulfillments() {
        // Given
        List<StoreFulfillment> fulfillments = Arrays.asList(
                createFulfillment(1L, 100L, "WH001"),
                createFulfillment(1L, 101L, "WH002")
        );
        when(repository.findAll()).thenReturn(fulfillments);
        
        // When
        List<StoreFulfillment> result = service.getAllFulfillments();
        
        // Then
        assertEquals(2, result.size(), "Should return 2 fulfillments");
        verify(repository).findAll();
    }
    
    @Test
    @DisplayName("Should retrieve fulfillments by store ID")
    void shouldGetFulfillmentsByStore() {
        // Given
        Long storeId = 1L;
        List<StoreFulfillment> storeFulfillments = Arrays.asList(
                createFulfillment(storeId, 100L, "WH001"),
                createFulfillment(storeId, 101L, "WH002")
        );
        when(repository.findByStoreId(storeId)).thenReturn(storeFulfillments);
        
        // When
        List<StoreFulfillment> result = service.getFulfillmentsByStore(storeId);
        
        // Then
        assertEquals(2, result.size(), "Should return 2 fulfillments for store");
        assertTrue(result.stream().allMatch(f -> f.storeId.equals(storeId)), "All results should be for the given store");
        verify(repository).findByStoreId(storeId);
    }
    
    @Test
    @DisplayName("Should retrieve fulfillments by product ID")
    void shouldGetFulfillmentsByProduct() {
        // Given
        Long productId = 100L;
        List<StoreFulfillment> productFulfillments = Arrays.asList(
                createFulfillment(1L, productId, "WH001"),
                createFulfillment(2L, productId, "WH002")
        );
        when(repository.findByProductId(productId)).thenReturn(productFulfillments);
        
        // When
        List<StoreFulfillment> result = service.getFulfillmentsByProduct(productId);
        
        // Then
        assertEquals(2, result.size(), "Should return 2 fulfillments for product");
        assertTrue(result.stream().allMatch(f -> f.productId.equals(productId)), "All results should be for the given product");
        verify(repository).findByProductId(productId);
    }
    
    @Test
    @DisplayName("Should retrieve fulfillments by warehouse business unit code")
    void shouldGetFulfillmentsByWarehouse() {
        // Given
        String warehouseCode = "WH001";
        List<StoreFulfillment> warehouseFulfillments = Arrays.asList(
                createFulfillment(1L, 100L, warehouseCode),
                createFulfillment(2L, 101L, warehouseCode)
        );
        when(repository.findByWarehouseBusinessUnitCode(warehouseCode)).thenReturn(warehouseFulfillments);
        
        // When
        List<StoreFulfillment> result = service.getFulfillmentsByWarehouse(warehouseCode);
        
        // Then
        assertEquals(2, result.size(), "Should return 2 fulfillments for warehouse");
        assertTrue(result.stream().allMatch(f -> f.warehouseBusinessUnitCode.equals(warehouseCode)), "All results should be for the given warehouse");
        verify(repository).findByWarehouseBusinessUnitCode(warehouseCode);
    }
    
    private StoreFulfillment createFulfillment(Long storeId, Long productId, String warehouseCode) {
        StoreFulfillment sf = new StoreFulfillment(storeId, productId, warehouseCode);
        sf.id = 1L;
        return sf;
    }
}
