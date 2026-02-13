package com.fulfilment.application.monolith.associations.domain.ports;

import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import java.util.List;

public interface StoreFulfillmentRepository {
    StoreFulfillment save(StoreFulfillment fulfillment);
    void delete(Long id);
    List<StoreFulfillment> findAll();
    List<StoreFulfillment> findByStoreId(Long storeId);
    List<StoreFulfillment> findByProductId(Long productId);
    List<StoreFulfillment> findByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode);
    List<StoreFulfillment> findByStoreIdAndProductId(Long storeId, Long productId);
    
    // Constraint check queries
    long countByStoreId(Long storeId);
    long countByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode);
    long countDistinctProductsByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode);
    long countDistinctWarehousesByStoreIdAndProductId(Long storeId, Long productId);
}
