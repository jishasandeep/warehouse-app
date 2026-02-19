package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.Objects;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(ReplaceWarehouseUseCase.class.getName());

  private final WarehouseStore warehouseStore;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    LOGGER.infof(
        "Replacing warehouse unit code=%s",
        newWarehouse != null ? newWarehouse.businessUnitCode : null);
    // Validate that the business unit code exists
    if (newWarehouse!= null && newWarehouse.businessUnitCode == null || Objects.requireNonNull(newWarehouse).businessUnitCode.trim().isEmpty()) {
      LOGGER.warn("Missing business unit code for warehouse replacement.");
      throw new InvalidWarehouseException("Business unit code is required and cannot be empty.");
    }

    Warehouse existingWarehouse = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existingWarehouse == null) {
      LOGGER.warnf(
          "Warehouse not found for replacement, business unit code=%s",
          newWarehouse.businessUnitCode);
      throw new WarehouseNotFoundException(newWarehouse.businessUnitCode);
    }

    // Check if the warehouse is archived
    if (existingWarehouse.archivedAt != null) {
      LOGGER.warnf(
          "Cannot replace archived warehouse, business unit code=%s",
          newWarehouse.businessUnitCode);
      throw new InvalidWarehouseException(
          "Cannot replace an archived warehouse. Business unit code: " + newWarehouse.businessUnitCode);
    }

    // Capacity Accommodation - Ensure the new warehouse's capacity can accommodate the stock
    // from the warehouse being replaced
    if (newWarehouse.capacity == null || newWarehouse.capacity <= 0) {
      LOGGER.warnf(
          "Invalid replacement capacity, business unit code=%s, capacity=%s",
          newWarehouse.businessUnitCode,
          newWarehouse.capacity);
      throw new InvalidWarehouseException("New warehouse capacity must be greater than 0.");
    }

    if (newWarehouse.capacity < existingWarehouse.stock) {
      LOGGER.warnf(
        "Replacement capacity too small, business unit code=%s, capacity=%s, stock=%s",
        newWarehouse.businessUnitCode,
        newWarehouse.capacity,
        existingWarehouse.stock);
      throw new InvalidWarehouseException(
        "New warehouse capacity ("
          + newWarehouse.capacity
          + ") cannot accommodate the stock from the existing warehouse ("
          + existingWarehouse.stock
          + ").");
    }

    // Stock Matching - Confirm that the stock of the new warehouse matches the stock of the
    // previous warehouse
    if (newWarehouse.stock == null || newWarehouse.stock < 0) {
      LOGGER.warnf(
          "Invalid replacement stock, business unit code=%s, stock=%s",
          newWarehouse.businessUnitCode,
          newWarehouse.stock);
      throw new InvalidWarehouseException("Warehouse stock cannot be negative.");
    }

    if (!newWarehouse.stock.equals(existingWarehouse.stock)) {
      LOGGER.warnf(
        "Stock mismatch on replacement, business unit code=%s, newStock=%s, oldStock=%s",
        newWarehouse.businessUnitCode,
        newWarehouse.stock,
        existingWarehouse.stock);
      throw new InvalidWarehouseException(
        "Stock mismatch: new warehouse stock ("
          + newWarehouse.stock
          + ") must match existing warehouse stock ("
          + existingWarehouse.stock
          + ").");
    }

    // Update the warehouse
    warehouseStore.update(newWarehouse);
    LOGGER.infof("Warehouse replaced: business unit code=%s", newWarehouse.businessUnitCode);
  }
}

