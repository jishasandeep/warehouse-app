package com.fulfilment.application.monolith.associations.adapters.restapi;

import com.fulfilment.application.monolith.associations.domain.exceptions.FulfillmentConstraintException;
import com.fulfilment.application.monolith.associations.domain.exceptions.InvalidFulfillmentRequestException;
import com.fulfilment.application.monolith.associations.domain.models.StoreFulfillment;
import com.fulfilment.application.monolith.associations.domain.services.StoreFulfillmentService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

@Path("/fulfillments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StoreFulfillmentResource {
    
    private static final Logger LOGGER = Logger.getLogger(StoreFulfillmentResource.class);
    
    @Inject
    StoreFulfillmentService service;
    
    @GET
    public List<StoreFulfillment> getAll() {
        return service.getAllFulfillments();
    }
    
    @GET
    @Path("/store/{storeId}")
    public List<StoreFulfillment> getByStore(@PathParam("storeId") Long storeId) {
        return service.getFulfillmentsByStore(storeId);
    }
    
    @GET
    @Path("/product/{productId}")
    public List<StoreFulfillment> getByProduct(@PathParam("productId") Long productId) {
        return service.getFulfillmentsByProduct(productId);
    }
    
    @GET
    @Path("/warehouse/{warehouseCode}")
    public List<StoreFulfillment> getByWarehouse(@PathParam("warehouseCode") String warehouseCode) {
        return service.getFulfillmentsByWarehouse(warehouseCode);
    }
    
    @POST
    @Transactional
    public Response addFulfillment(FulfillmentRequest request) throws FulfillmentConstraintException {
        if (request.storeId == null) {
            throw new InvalidFulfillmentRequestException("storeId is required", "storeId");
        }
        if (request.productId == null) {
            throw new InvalidFulfillmentRequestException("productId is required", "productId");
        }
        if (request.warehouseBusinessUnitCode == null || request.warehouseBusinessUnitCode.isBlank()) {
            throw new InvalidFulfillmentRequestException("warehouseBusinessUnitCode is required", "warehouseBusinessUnitCode");
        }
        
        StoreFulfillment fulfillment = service.addFulfillment(
                request.storeId, 
                request.productId, 
                request.warehouseBusinessUnitCode);
        
        return Response.status(Response.Status.CREATED).entity(fulfillment).build();
    }
    
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response removeFulfillment(@PathParam("id") Long id) {
        service.removeFulfillment(id);
        return Response.noContent().build();
    }
    
    public static class FulfillmentRequest {
        public Long storeId;
        public Long productId;
        public String warehouseBusinessUnitCode;
    }
    

}
