package com.fulfilment.application.monolith.associations.adapters.database;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "store_fulfillment",
       uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "product_id", "warehouse_business_unit_code"}))
public class DBStoreFulfillment extends PanacheEntity {
    
    @Column(name = "store_id", nullable = false)
    public Long storeId;
    
    @Column(name = "product_id", nullable = false)
    public Long productId;
    
    @Column(name = "warehouse_business_unit_code", nullable = false)
    public String warehouseBusinessUnitCode;
}
