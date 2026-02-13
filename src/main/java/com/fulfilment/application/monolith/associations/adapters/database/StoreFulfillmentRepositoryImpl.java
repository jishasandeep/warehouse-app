package com.fulfilment.application.monolith.associations.adapters.database;

import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import com.fulfilment.application.monolith.associations.domain.ports.StoreFulfillmentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class StoreFulfillmentRepositoryImpl implements StoreFulfillmentRepository {
    
    @Inject
    EntityManager em;

    @Override
    public StoreFulfillment save(StoreFulfillment fulfillment) {
        DBStoreFulfillment entity = new DBStoreFulfillment();
        if (fulfillment.id != null) {
            entity.id = fulfillment.id;
        }
        entity.storeId = fulfillment.storeId;
        entity.productId = fulfillment.productId;
        entity.warehouseBusinessUnitCode = fulfillment.warehouseBusinessUnitCode;
        
        em.persist(entity);
        
        return mapToDomain(entity);
    }

    @Override
    public void delete(Long id) {
        DBStoreFulfillment entity = em.find(DBStoreFulfillment.class, id);
        if (entity != null) {
            em.remove(entity);
        }
    }

    @Override
    public List<StoreFulfillment> findAll() {
        return em.createQuery("SELECT sf FROM DBStoreFulfillment sf", DBStoreFulfillment.class)
                .getResultList()
                .stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreFulfillment> findByStoreId(Long storeId) {
        return em.createQuery("SELECT sf FROM DBStoreFulfillment sf WHERE sf.storeId = :storeId", DBStoreFulfillment.class)
                .setParameter("storeId", storeId)
                .getResultList()
                .stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreFulfillment> findByProductId(Long productId) {
        return em.createQuery("SELECT sf FROM DBStoreFulfillment sf WHERE sf.productId = :productId", DBStoreFulfillment.class)
                .setParameter("productId", productId)
                .getResultList()
                .stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreFulfillment> findByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode) {
        return em.createQuery("SELECT sf FROM DBStoreFulfillment sf WHERE sf.warehouseBusinessUnitCode = :code", DBStoreFulfillment.class)
                .setParameter("code", warehouseBusinessUnitCode)
                .getResultList()
                .stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreFulfillment> findByStoreIdAndProductId(Long storeId, Long productId) {
        return em.createQuery("SELECT sf FROM DBStoreFulfillment sf WHERE sf.storeId = :storeId AND sf.productId = :productId", DBStoreFulfillment.class)
                .setParameter("storeId", storeId)
                .setParameter("productId", productId)
                .getResultList()
                .stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countByStoreId(Long storeId) {
        return em.createQuery("SELECT COUNT(sf) FROM DBStoreFulfillment sf WHERE sf.storeId = :storeId", Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();
    }

    @Override
    public long countByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode) {
        return em.createQuery("SELECT COUNT(sf) FROM DBStoreFulfillment sf WHERE sf.warehouseBusinessUnitCode = :code", Long.class)
                .setParameter("code", warehouseBusinessUnitCode)
                .getSingleResult();
    }

    @Override
    public long countDistinctProductsByWarehouseBusinessUnitCode(String warehouseBusinessUnitCode) {
        return em.createQuery("SELECT COUNT(DISTINCT sf.productId) FROM DBStoreFulfillment sf WHERE sf.warehouseBusinessUnitCode = :code", Long.class)
                .setParameter("code", warehouseBusinessUnitCode)
                .getSingleResult();
    }

    @Override
    public long countDistinctWarehousesByStoreIdAndProductId(Long storeId, Long productId) {
        return em.createQuery("SELECT COUNT(DISTINCT sf.warehouseBusinessUnitCode) FROM DBStoreFulfillment sf WHERE sf.storeId = :storeId AND sf.productId = :productId", Long.class)
                .setParameter("storeId", storeId)
                .setParameter("productId", productId)
                .getSingleResult();
    }

    private StoreFulfillment mapToDomain(DBStoreFulfillment entity) {
        StoreFulfillment domain = new StoreFulfillment();
        domain.id = entity.id;
        domain.storeId = entity.storeId;
        domain.productId = entity.productId;
        domain.warehouseBusinessUnitCode = entity.warehouseBusinessUnitCode;
        return domain;
    }
}
