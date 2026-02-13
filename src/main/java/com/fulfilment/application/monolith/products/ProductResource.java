package com.fulfilment.application.monolith.products;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.products.exception.InvalidProductException;
import com.fulfilment.application.monolith.products.exception.ProductNotFoundException;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import org.jboss.logging.Logger;

@Path("product")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class ProductResource {

  @Inject ProductRepository productRepository;

  private static final Logger LOGGER = Logger.getLogger(ProductResource.class.getName());

  @GET
  @CacheResult(cacheName = "product-list")
  public List<Product> get() {
    return productRepository.getAllSorted();
  }

  @GET
  @Path("{id}")
  @CacheResult(cacheName = "product-by-id")
  public Product getSingle(Long id) {
    Product entity = productRepository.findById(id);
    if (entity == null) {
        throw new ProductNotFoundException(id);
    }
    return entity;
  }

  @POST
  @Transactional
  @CacheInvalidateAll(cacheName = "product-list")
  public Response create(Product product) {
    if (product.id != null) {
        throw new InvalidProductException(
                "Id must not be provided for new product"
        );
    }

    if (product.name == null || product.name.trim().isEmpty()) {
      throw new InvalidProductException("Product name must be provided");
    }

    Product existing = productRepository.findByName(product.name);
    if (existing != null) {
      return Response.ok(existing).status(200).build();
    }

    productRepository.create(product);
    return Response.ok(product).status(201).build();
  }

  @PUT
  @Path("{id}")
  @Transactional
  @CacheInvalidateAll(cacheName = "product-list")
  @CacheInvalidate(cacheName = "product-by-id")
  public Product update(@CacheKey Long id, Product product) {
    if (product.name == null) {
        throw new InvalidProductException(
                "Product name must be provided"
        );
    }

    Product entity = productRepository.findById(id);

    if (entity == null) {
        throw new ProductNotFoundException(id);
    }

    entity.name = product.name;
    entity.description = product.description;
    entity.price = product.price;
    entity.stock = product.stock;

    productRepository.update(entity);

    return entity;
  }

  @DELETE
  @Path("{id}")
  @Transactional
  @CacheInvalidateAll(cacheName = "product-list")
  @CacheInvalidate(cacheName = "product-by-id")
  public Response delete(@CacheKey Long id) {
    Product entity = productRepository.findById(id);
    if (entity == null) {
        throw new ProductNotFoundException(id);
    }
    productRepository.delete(entity);
    return Response.status(204).build();
  }

}
