package com.fulfilment.application.monolith.stores;

import com.fulfilment.application.monolith.stores.exception.InvalidStoreException;
import com.fulfilment.application.monolith.stores.exception.StoreNotFoundException;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import jakarta.transaction.Transactional;
import java.util.List;
import org.jboss.logging.Logger;

@Path("stores")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class StoreResource {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  @Inject StoreRepository storeRepository;

  @Inject TransactionCallbackService txCallbacks;

  private static final Logger LOGGER = Logger.getLogger(StoreResource.class.getName());

  @GET
  @CacheResult(cacheName = "store-list")
  public List<Store> get() {
    return storeRepository.getAllSorted();
  }

  @GET
  @Path("{id}")
  @CacheResult(cacheName = "store-by-id")
  public Store getSingle(Long id) {
    Store entity = storeRepository.findById(id);
    if (entity == null) {
      throw new StoreNotFoundException(id);
    }
    return entity;
  }

  @POST
  @Transactional
  @CacheInvalidateAll(cacheName = "store-list")
  public Response create(Store store) {
    if (store.id != null) {
      throw new InvalidStoreException("Id must not be provided for new store");
    }

    storeRepository.create(store);

    txCallbacks.executeAfterCommit(() -> legacyStoreManagerGateway.createStoreOnLegacySystem(store));

    return Response.ok(store).status(201).build();
  }

  @PUT
  @Path("{id}")
  @Transactional
  @CacheInvalidateAll(cacheName = "store-list")
  @CacheInvalidate(cacheName = "store-by-id")
  public Store update(@CacheKey Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new InvalidStoreException("Store name must be provided");
    }

    Store entity = storeRepository.findById(id);

    if (entity == null) {
      throw new StoreNotFoundException(id);
    }

    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;

    storeRepository.update(entity);

    txCallbacks.executeAfterCommit(() -> legacyStoreManagerGateway.updateStoreOnLegacySystem(entity));

    return entity;
  }

  @PATCH
  @Path("{id}")
  @Transactional
  @CacheInvalidateAll(cacheName = "store-list")
  @CacheInvalidate(cacheName = "store-by-id")
  public Store patch(@CacheKey Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new InvalidStoreException("Store name must be provided");
    }

    Store entity = storeRepository.findById(id);

    if (entity == null) {
      throw new StoreNotFoundException(id);
    }

    if (entity.name != null) {
      entity.name = updatedStore.name;
    }

    if (entity.quantityProductsInStock != 0) {
      entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    }

    storeRepository.update(entity);

    txCallbacks.executeAfterCommit(() -> legacyStoreManagerGateway.updateStoreOnLegacySystem(entity));

    return entity;
  }

  @DELETE
  @Path("{id}")
  @Transactional
  @CacheInvalidateAll(cacheName = "store-list")
  @CacheInvalidate(cacheName = "store-by-id")
  public Response delete(@CacheKey Long id) {
    Store entity = storeRepository.findById(id);
    if (entity == null) {
      throw new StoreNotFoundException(id);
    }
    storeRepository.delete(entity);
    txCallbacks.executeAfterCommit(() -> legacyStoreManagerGateway.deleteStoreOnLegacySystem(entity));
    return Response.status(204).build();
  }
}
