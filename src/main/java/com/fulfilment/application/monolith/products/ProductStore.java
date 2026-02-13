package com.fulfilment.application.monolith.products;

import java.util.List;

public interface ProductStore {
  List<Product> getAllSorted();

  Product findById(Long id);

  void create(Product product);

  void update(Product product);

  void delete(Product product);

  Product findByName(String name);
}
