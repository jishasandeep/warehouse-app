package com.fulfilment.application.monolith.warehouses.exception;

public class WarehouseNotFoundException extends RuntimeException {

  public WarehouseNotFoundException(String businessUnitCode) {
    super("Warehouse with business unit code '" + businessUnitCode + "' does not exist.");
  }
}
