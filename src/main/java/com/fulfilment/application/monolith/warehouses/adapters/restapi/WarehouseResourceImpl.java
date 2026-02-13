package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseNotFoundException;
import com.warehouse.api.WarehouseResource;

import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

import static com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper.mapToBean;
import static com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper.mapToDomain;

@ApplicationScoped
public class WarehouseResourceImpl implements WarehouseResource {

  private static final Logger LOGGER = Logger.getLogger(WarehouseResourceImpl.class.getName());

  @Inject
  private WarehouseStore warehouseStore;

  @Inject
  private CreateWarehouseOperation createWarehouseOperation;

  @Inject
  private ArchiveWarehouseOperation archiveWarehouseOperation;

  @Inject
  private ReplaceWarehouseOperation replaceWarehouseOperation;

  @Override
  @CacheResult(cacheName = "warehouse-list")
  public List<com.warehouse.api.beans.Warehouse> listAllWarehousesUnits() {
    LOGGER.info("Listing all warehouses");
    return warehouseStore.getAllWarehouses().stream()
        .map(WarehouseMapper::mapToBean)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  @CacheInvalidateAll(cacheName = "warehouse-list")
  public com.warehouse.api.beans.Warehouse createANewWarehouseUnit(@Valid @NotNull com.warehouse.api.beans.Warehouse data) {
    LOGGER.infof("Creating warehouse via API, business unit code=%s", data != null ? data.getId() : null);
    if (data.getId() == null || data.getId().trim().isEmpty()) {
      throw new InvalidWarehouseException("Business unit code is required and cannot be empty.");
    }

    Warehouse existing = warehouseStore.findByBusinessUnitCode(data.getId());
    if (existing != null) {
      LOGGER.infof("Warehouse already exists for id=%s, returning existing", data.getId());
      return mapToBean(existing);
    }

    Warehouse domainWarehouse = mapToDomain(data);
    createWarehouseOperation.create(domainWarehouse);

    return mapToBean(domainWarehouse);
  }

  @Override
  @CacheResult(cacheName = "warehouse-by-id")
  public com.warehouse.api.beans.Warehouse getAWarehouseUnitByID(String id) {
    LOGGER.infof("Fetching warehouse by id=%s", id);
    Warehouse warehouse = warehouseStore.findByBusinessUnitCode(id);
    if (warehouse == null) {
      LOGGER.warnf("Warehouse not found for id=%s", id);
      throw new WarehouseNotFoundException(id);
    }

    return mapToBean(warehouse);
  }

  @Override
  @Transactional
  @CacheInvalidateAll(cacheName = "warehouse-list")
  @CacheInvalidate(cacheName = "warehouse-by-id")
  public void archiveAWarehouseUnitByID(@CacheKey String id) {
    LOGGER.infof("Archiving warehouse by id=%s", id);
    Warehouse warehouse = warehouseStore.findByBusinessUnitCode(id);
    if (warehouse == null) {
      LOGGER.warnf("Warehouse not found for archive, id=%s", id);
      throw new WarehouseNotFoundException(id);
    }

    archiveWarehouseOperation.archive(warehouse);
  }

  @Override
  @Transactional
  @CacheInvalidateAll(cacheName = "warehouse-list")
  @CacheInvalidateAll(cacheName = "warehouse-by-id")
  public com.warehouse.api.beans.Warehouse replaceAWarehouseUnit(
      @Valid @NotNull com.warehouse.api.beans.Warehouse data) {
    LOGGER.infof("Replacing warehouse via API, business unit code=%s", data != null ? data.getId() : null);
    if (data.getId() == null || data.getId().trim().isEmpty()) {
      throw new InvalidWarehouseException("Business unit code is required and cannot be empty.");
    }

    Warehouse existing = warehouseStore.findByBusinessUnitCode(data.getId());
    Warehouse candidate = mapToDomain(data);
    if (existing != null && isEquivalent(existing, candidate)) {
      LOGGER.infof("Warehouse already matches request for id=%s, returning existing", data.getId());
      return mapToBean(existing);
    }

    replaceWarehouseOperation.replace(candidate);

    return mapToBean(candidate);
  }

  private boolean isEquivalent(Warehouse existing, Warehouse candidate) {
    return Objects.equals(existing.businessUnitCode, candidate.businessUnitCode)
        && Objects.equals(existing.location, candidate.location)
        && Objects.equals(existing.capacity, candidate.capacity)
        && Objects.equals(existing.stock, candidate.stock);
  }


}
