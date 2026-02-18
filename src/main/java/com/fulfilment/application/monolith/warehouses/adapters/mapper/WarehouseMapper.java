package com.fulfilment.application.monolith.warehouses.adapters.mapper;

import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class WarehouseMapper {
    private WarehouseMapper(){}

    public static com.warehouse.api.beans.Warehouse mapToBean(Warehouse warehouse) {
        com.warehouse.api.beans.Warehouse bean = new com.warehouse.api.beans.Warehouse();
        bean.setId(warehouse.businessUnitCode);
        bean.setLocation(warehouse.location);
        bean.setCapacity(warehouse.capacity);
        bean.setStock(warehouse.stock);
        return bean;
    }

    public static Warehouse mapToDomain(com.warehouse.api.beans.Warehouse bean) {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = bean.getId();
        warehouse.location = bean.getLocation();
        warehouse.capacity = bean.getCapacity();
        warehouse.stock = bean.getStock();
        return warehouse;
    }

    public static DbWarehouse mapToPersistence(Warehouse warehouse) {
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

    public static Warehouse mapToDomain(DbWarehouse dbWarehouse) {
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
