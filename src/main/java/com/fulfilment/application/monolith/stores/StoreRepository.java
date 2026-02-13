package com.fulfilment.application.monolith.stores;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class StoreRepository implements StoreStore, PanacheRepository<Store> {

  @Override
  public List<Store> getAllSorted() {
    return listAll(Sort.by("name"));
  }

  @Override
  public Store findById(Long id) {
    return find("id", id).firstResult();
  }

  @Override
  public void create(Store store) {
    persist(store);
  }

  @Override
  public void update(Store store) {
    persistAndFlush(store);
  }

  @Override
  public void delete(Store store) {
    PanacheRepository.super.delete(store);
  }

  @Override
  public Store findByName(String name) {
    return find("name", name).firstResult();
  }
}
