package com.fulfilment.application.monolith.associations.domain.exceptions;

public class MaxProductsPerWarehouseException extends FulfillmentConstraintException {
    private final String warehouseBusinessUnitCode;
    private final int currentCount;
    private final int maxAllowed;
    
    public MaxProductsPerWarehouseException(String warehouseBusinessUnitCode, int currentCount, int maxAllowed) {
        super(String.format("Warehouse %s already has %d different products (max %d allowed)", 
                warehouseBusinessUnitCode, currentCount, maxAllowed));
        this.warehouseBusinessUnitCode = warehouseBusinessUnitCode;
        this.currentCount = currentCount;
        this.maxAllowed = maxAllowed;
    }
    
    public String getWarehouseBusinessUnitCode() {
        return warehouseBusinessUnitCode;
    }
    
    public int getCurrentCount() {
        return currentCount;
    }
    
    public int getMaxAllowed() {
        return maxAllowed;
    }
}
