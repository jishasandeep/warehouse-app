package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

import static com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper.mapToDomain;
import static com.fulfilment.application.monolith.warehouses.adapters.mapper.WarehouseMapper.mapToPersistence;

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
    DbWarehouse dbWarehouse = find("businessUnitCode = :bUnitCode and archivedAt is null",
            Parameters.with("bUnitCode",warehouse.businessUnitCode))
            .firstResult();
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
    return find("location = :loc and archivedAt is null", Parameters.with("loc",location))
            .stream()
            .map(WarehouseMapper::mapToDomain)
            .collect(Collectors.toList());
  }

  @Override
  public List<Warehouse> getAllWarehouses() {
    return find("archivedAt is null").stream()
        .map(WarehouseMapper::mapToDomain)
        .collect(Collectors.toList());
  }


}

