package com.fulfilment.application.monolith.associations.domain.exceptions;

public class MaxWarehousesPerStoreException extends FulfillmentConstraintException {
    private final Long storeId;
    private final int currentCount;
    private final int maxAllowed;
    
    public MaxWarehousesPerStoreException(Long storeId, int currentCount, int maxAllowed) {
        super(String.format("Store %d already has %d different warehouses (max %d allowed)", 
                storeId, currentCount, maxAllowed));
        this.storeId = storeId;
        this.currentCount = currentCount;
        this.maxAllowed = maxAllowed;
    }
    
    public Long getStoreId() {
        return storeId;
    }
    
    public int getCurrentCount() {
        return currentCount;
    }
    
    public int getMaxAllowed() {
        return maxAllowed;
    }
}
