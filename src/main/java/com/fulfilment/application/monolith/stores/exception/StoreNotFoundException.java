package com.fulfilment.application.monolith.stores.exception;

public class StoreNotFoundException extends RuntimeException {

  public StoreNotFoundException(Long id) {
    super("Store with id " + id + " does not exist.");
  }
}
