package com.fulfilment.application.monolith.products;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ProductRepository implements ProductStore, PanacheRepository<Product> {

  @Override
  public List<Product> getAllSorted() {
    return listAll(Sort.by("name"));
  }

  @Override
  public Product findById(Long id) {
    return find("id", id).firstResult();
  }

  @Override
  public void create(Product product) {
    persist(product);
  }

  @Override
  public void update(Product product) {
    persistAndFlush(product);
  }

  @Override
  public void delete(Product product) {
    PanacheRepository.super.delete(product);
  }

  @Override
  public Product findByName(String name) {
    return find("name", name).firstResult();
  }
}
