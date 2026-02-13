package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.LocationNotFoundException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseConflictException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.ZonedDateTime;
import org.jboss.logging.Logger;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(CreateWarehouseUseCase.class.getName());

  private final WarehouseStore warehouseStore;

  @Inject private LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void create(Warehouse warehouse) {
    LOGGER.infof(
      "Creating warehouse unit code=%s location=%s",
      warehouse != null ? warehouse.businessUnitCode : null,
      warehouse != null ? warehouse.location : null);
    // Business Unit Code Verification - ensure business unit code doesn't already exist
    if (warehouse.businessUnitCode == null || warehouse.businessUnitCode.trim().isEmpty()) {
      LOGGER.warn("Missing business unit code for warehouse creation.");
      throw new InvalidWarehouseException("Business unit code is required and cannot be empty.");
    }

    Warehouse existing = warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode);
    if (existing != null) {
      LOGGER.warnf(
        "Warehouse already exists for business unit code=%s",
        warehouse.businessUnitCode);
      throw new WarehouseConflictException(
        "Warehouse with business unit code '" + warehouse.businessUnitCode + "' already exists.");
    }

    // Location Validation - confirm location is valid
    if (warehouse.location == null || warehouse.location.trim().isEmpty()) {
      LOGGER.warnf(
          "Missing location for warehouse creation, business unit code=%s",
          warehouse.businessUnitCode);
      throw new InvalidWarehouseException("Warehouse location is required and cannot be empty.");
    }

    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) {
      LOGGER.warnf(
          "Invalid location=%s for business unit code=%s",
          warehouse.location,
          warehouse.businessUnitCode);
      throw new LocationNotFoundException(warehouse.location);
    }

    // Warehouse Creation Feasibility - check max warehouses not reached
    int currentWarehousesAtLocation =
        (int) warehouseStore.findAllByLocation(warehouse.location).stream().count();
    if (currentWarehousesAtLocation >= location.maxNumberOfWarehouses) {
      LOGGER.warnf(
        "Location capacity reached for location=%s, business unit code=%s",
        warehouse.location,
        warehouse.businessUnitCode);
      throw new WarehouseConflictException(
        "Cannot create warehouse at location '"
          + warehouse.location
          + "'. Maximum number of warehouses ("
          + location.maxNumberOfWarehouses
          + ") already reached.");
    }

    // Capacity Validation - ensure capacity is valid and not exceed location max capacity
    if (warehouse.capacity == null || warehouse.capacity <= 0) {
      LOGGER.warnf(
          "Invalid capacity for business unit code=%s, capacity=%s",
          warehouse.businessUnitCode,
          warehouse.capacity);
      throw new InvalidWarehouseException("Warehouse capacity must be greater than 0.");
    }

    if (warehouse.capacity > location.maxCapacity) {
      LOGGER.warnf(
        "Capacity exceeds location max for business unit code=%s, capacity=%s, locationMax=%s",
        warehouse.businessUnitCode,
        warehouse.capacity,
        location.maxCapacity);
      throw new InvalidWarehouseException(
        "Warehouse capacity ("
          + warehouse.capacity
          + ") exceeds location's maximum capacity ("
          + location.maxCapacity
          + ").");
    }

    // Stock Validation - ensure stock can be handled by capacity
    if (warehouse.stock == null || warehouse.stock < 0) {
      LOGGER.warnf(
          "Invalid stock for business unit code=%s, stock=%s",
          warehouse.businessUnitCode,
          warehouse.stock);
      throw new InvalidWarehouseException("Warehouse stock cannot be negative.");
    }

    if (warehouse.stock > warehouse.capacity) {
      LOGGER.warnf(
        "Stock exceeds capacity for business unit code=%s, stock=%s, capacity=%s",
        warehouse.businessUnitCode,
        warehouse.stock,
        warehouse.capacity);
      throw new InvalidWarehouseException(
        "Stock ("
          + warehouse.stock
          + ") exceeds the warehouse capacity ("
          + warehouse.capacity
          + ").");
    }

    // Set creation timestamp
    if (warehouse.creationAt == null) {
      warehouse.creationAt = ZonedDateTime.now();
    }

    // if all validations passed, create the warehouse
    warehouseStore.create(warehouse);
    LOGGER.infof("Warehouse created: business unit code=%s", warehouse.businessUnitCode);
  }
}
