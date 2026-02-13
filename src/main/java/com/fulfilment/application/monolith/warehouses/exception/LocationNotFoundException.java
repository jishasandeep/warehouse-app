package com.fulfilment.application.monolith.warehouses.exception;

public class LocationNotFoundException extends RuntimeException {

  public LocationNotFoundException(String location) {
    super("Location '" + location + "' does not exist.");
  }
}
