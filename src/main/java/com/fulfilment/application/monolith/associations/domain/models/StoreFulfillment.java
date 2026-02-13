package com.fulfilment.application.monolith.associations.domain.models;

import java.util.Objects;

/**
 * Domain model representing the association between Store, Product, and Warehouse.
 * Represents: "Warehouse X fulfills Product Y for Store Z"
 */
public class StoreFulfillment {
    public Long id;
    public Long storeId;
    public Long productId;
    public String warehouseBusinessUnitCode;

    public StoreFulfillment() {}

    public StoreFulfillment(Long storeId, Long productId, String warehouseBusinessUnitCode) {
        this.storeId = storeId;
        this.productId = productId;
        this.warehouseBusinessUnitCode = warehouseBusinessUnitCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StoreFulfillment that = (StoreFulfillment) o;
        return Objects.equals(storeId, that.storeId) &&
                Objects.equals(productId, that.productId) &&
                Objects.equals(warehouseBusinessUnitCode, that.warehouseBusinessUnitCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(storeId, productId, warehouseBusinessUnitCode);
    }
}
