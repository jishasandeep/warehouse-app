package com.fulfilment.application.monolith.warehouses.adapters.mapper;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;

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
}
