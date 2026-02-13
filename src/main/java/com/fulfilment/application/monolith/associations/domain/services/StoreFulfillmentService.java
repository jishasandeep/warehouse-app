package com.fulfilment.application.monolith.associations.domain.services;

import com.fulfilment.application.monolith.associations.domain.exceptions.FulfillmentConstraintException;
import com.fulfilment.application.monolith.associations.domain.exceptions.MaxProductsPerWarehouseException;
import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerProductPerStoreException;
import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerStoreException;
import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import com.fulfilment.application.monolith.associations.domain.ports.StoreFulfillmentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
public class StoreFulfillmentService {
    
    private static final Logger LOGGER = Logger.getLogger(StoreFulfillmentService.class);
    
    private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
    private static final int MAX_WAREHOUSES_PER_STORE = 3;
    private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;
    
    @Inject
    StoreFulfillmentRepository repository;
    
    /**
     * Add a fulfillment association with constraint validation.
     * 
     * Constraints:
     * 1. Each Product can be fulfilled by max 2 different Warehouses per Store
     * 2. Each Store can be fulfilled by max 3 different Warehouses
     * 3. Each Warehouse can store max 5 types of Products
     */
    public StoreFulfillment addFulfillment(Long storeId, Long productId, String warehouseBusinessUnitCode) 
            throws FulfillmentConstraintException {
        
        LOGGER.infof("Adding fulfillment: Store=%d, Product=%d, Warehouse=%s", storeId, productId, warehouseBusinessUnitCode);
        
        // Check if association already exists
        List<StoreFulfillment> existing = repository.findByStoreIdAndProductId(storeId, productId);
        for (StoreFulfillment sf : existing) {
            if (sf.warehouseBusinessUnitCode.equals(warehouseBusinessUnitCode)) {
                LOGGER.warnf("Fulfillment already exists: Store=%d, Product=%d, Warehouse=%s", 
                        storeId, productId, warehouseBusinessUnitCode);
                return sf; // Idempotent - return existing
            }
        }
        
        // Constraint 1: Product can be fulfilled by max 2 warehouses per store
        long warehousesForProductInStore = repository.countDistinctWarehousesByStoreIdAndProductId(storeId, productId);
        if (warehousesForProductInStore >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
            throw new MaxWarehousesPerProductPerStoreException(storeId, productId, MAX_WAREHOUSES_PER_PRODUCT_PER_STORE);
        }
        
        // Constraint 2: Store can be fulfilled by max 3 different warehouses
        List<StoreFulfillment> storeAssociations = repository.findByStoreId(storeId);
        long distinctWarehousesInStore = storeAssociations.stream()
                .map(sf -> sf.warehouseBusinessUnitCode)
                .distinct()
                .count();
        
        boolean warehouseAlreadyInStore = storeAssociations.stream()
                .anyMatch(sf -> sf.warehouseBusinessUnitCode.equals(warehouseBusinessUnitCode));
        
        if (!warehouseAlreadyInStore && distinctWarehousesInStore >= MAX_WAREHOUSES_PER_STORE) {
            throw new MaxWarehousesPerStoreException(storeId, (int) distinctWarehousesInStore, MAX_WAREHOUSES_PER_STORE);
        }
        
        // Constraint 3: Warehouse can store max 5 types of products
        long productsInWarehouse = repository.countDistinctProductsByWarehouseBusinessUnitCode(warehouseBusinessUnitCode);
        
        List<StoreFulfillment> warehouseAssociations = repository.findByWarehouseBusinessUnitCode(warehouseBusinessUnitCode);
        boolean productAlreadyInWarehouse = warehouseAssociations.stream()
                .anyMatch(sf -> sf.productId.equals(productId));
        
        if (!productAlreadyInWarehouse && productsInWarehouse >= MAX_PRODUCTS_PER_WAREHOUSE) {
            throw new MaxProductsPerWarehouseException(warehouseBusinessUnitCode, (int) productsInWarehouse, MAX_PRODUCTS_PER_WAREHOUSE);
        }
        
        // All constraints passed, save the association
        StoreFulfillment fulfillment = new StoreFulfillment(storeId, productId, warehouseBusinessUnitCode);
        StoreFulfillment saved = repository.save(fulfillment);
        
        LOGGER.infof("Fulfillment created with id=%d", saved.id);
        return saved;
    }
    
    public void removeFulfillment(Long id) {
        LOGGER.infof("Removing fulfillment id=%d", id);
        repository.delete(id);
    }
    
    public List<StoreFulfillment> getAllFulfillments() {
        return repository.findAll();
    }
    
    public List<StoreFulfillment> getFulfillmentsByStore(Long storeId) {
        return repository.findByStoreId(storeId);
    }
    
    public List<StoreFulfillment> getFulfillmentsByProduct(Long productId) {
        return repository.findByProductId(productId);
    }
    
    public List<StoreFulfillment> getFulfillmentsByWarehouse(String warehouseBusinessUnitCode) {
        return repository.findByWarehouseBusinessUnitCode(warehouseBusinessUnitCode);
    }
}
