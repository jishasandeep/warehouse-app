package com.fulfilment.application.monolith.stores;

import java.util.List;

public interface StoreStore {
  List<Store> getAllSorted();

  Store findById(Long id);

  void create(Store store);

  void update(Store store);

  void delete(Store store);

  Store findByName(String name);
}
