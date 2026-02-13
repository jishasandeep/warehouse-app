package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.ZonedDateTime;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(ArchiveWarehouseUseCase.class.getName());

  private final WarehouseStore warehouseStore;

  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void archive(Warehouse warehouse) {
    LOGGER.infof(
        "Archiving warehouse unit code=%s",
        warehouse != null ? warehouse.businessUnitCode : null);
    if (warehouse.businessUnitCode == null || warehouse.businessUnitCode.trim().isEmpty()) {
      LOGGER.warn("Missing business unit code for warehouse archive.");
      throw new InvalidWarehouseException("Business unit code is required and cannot be empty.");
    }

    // Check if warehouse exists
    Warehouse existingWarehouse = warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode);
    if (existingWarehouse == null) {
      LOGGER.warnf(
        "Warehouse not found for archive, business unit code=%s",
        warehouse.businessUnitCode);
      throw new WarehouseNotFoundException(warehouse.businessUnitCode);
    }

    // Set the archive timestamp
    existingWarehouse.archivedAt = ZonedDateTime.now();

    // Update the warehouse with the archive timestamp
    warehouseStore.update(existingWarehouse);
    LOGGER.infof("Warehouse archived: business unit code=%s", existingWarehouse.businessUnitCode);
  }
}

