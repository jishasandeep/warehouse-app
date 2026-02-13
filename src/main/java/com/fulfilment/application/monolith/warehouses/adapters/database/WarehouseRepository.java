package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  private static final Logger LOGGER = Logger.getLogger(WarehouseRepository.class.getName());

  @Override
  public void create(Warehouse warehouse) {
    LOGGER.infof(
        "Persisting warehouse business unit code=%s",
        warehouse != null ? warehouse.businessUnitCode : null);
    DbWarehouse dbWarehouse = mapToPersistence(warehouse);
    persist(dbWarehouse);
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (dbWarehouse != null) {
      LOGGER.infof("Updating warehouse business unit code=%s", warehouse.businessUnitCode);
      dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
      dbWarehouse.location = warehouse.location;
      dbWarehouse.capacity = warehouse.capacity;
      dbWarehouse.stock = warehouse.stock;
      dbWarehouse.archivedAt =
          warehouse.archivedAt != null ? LocalDateTime.from(warehouse.archivedAt) : null;
      persistAndFlush(dbWarehouse);
    }
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (dbWarehouse != null) {
      LOGGER.infof("Removing warehouse business unit code=%s", warehouse.businessUnitCode);
      delete(dbWarehouse);
    }
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse dbWarehouse = find("businessUnitCode", buCode).firstResult();
    return dbWarehouse != null ? mapToDomain(dbWarehouse) : null;
  }

  @Override
  public List<Warehouse> findAllByLocation(String location) {
    return find("location", location).stream()
        .filter(dw -> dw.archivedAt == null)
        .map(this::mapToDomain)
        .collect(Collectors.toList());
  }

  @Override
  public List<Warehouse> getAllWarehouses() {
    return listAll().stream()
        .filter(dw -> dw.archivedAt == null)
        .map(this::mapToDomain)
        .collect(Collectors.toList());
  }

  private DbWarehouse mapToPersistence(Warehouse warehouse) {
    DbWarehouse dbWarehouse = new DbWarehouse();
    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt =
        warehouse.creationAt != null ? LocalDateTime.from(warehouse.creationAt) : LocalDateTime.now();
    dbWarehouse.archivedAt =
        warehouse.archivedAt != null ? LocalDateTime.from(warehouse.archivedAt) : null;
    return dbWarehouse;
  }

  private Warehouse mapToDomain(DbWarehouse dbWarehouse) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = dbWarehouse.businessUnitCode;
    warehouse.location = dbWarehouse.location;
    warehouse.capacity = dbWarehouse.capacity;
    warehouse.stock = dbWarehouse.stock;
    warehouse.creationAt =
      dbWarehouse.createdAt != null ? dbWarehouse.createdAt.atZone(ZoneId.systemDefault()) : null;
    warehouse.archivedAt =
      dbWarehouse.archivedAt != null ? dbWarehouse.archivedAt.atZone(ZoneId.systemDefault()) : null;
    return warehouse;
  }
}

