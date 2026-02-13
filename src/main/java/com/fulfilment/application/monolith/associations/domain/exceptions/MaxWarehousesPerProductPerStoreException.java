package com.fulfilment.application.monolith.associations.domain.exceptions;

public class MaxWarehousesPerProductPerStoreException extends FulfillmentConstraintException {
    private final Long storeId;
    private final Long productId;
    private final int maxAllowed;
    
    public MaxWarehousesPerProductPerStoreException(Long storeId, Long productId, int maxAllowed) {
        super(String.format("Product %d in Store %d already has %d warehouses (max %d allowed)", 
                productId, storeId, maxAllowed, maxAllowed));
        this.storeId = storeId;
        this.productId = productId;
        this.maxAllowed = maxAllowed;
    }
    
    public Long getStoreId() {
        return storeId;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public int getMaxAllowed() {
        return maxAllowed;
    }
}
