package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerProductPerStoreException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class MaxWarehousesPerProductPerStoreExceptionMapper implements ExceptionMapper<MaxWarehousesPerProductPerStoreException> {
    
    private static final Logger LOGGER = Logger.getLogger(MaxWarehousesPerProductPerStoreExceptionMapper.class);
    
    @Override
    public Response toResponse(MaxWarehousesPerProductPerStoreException exception) {
        LOGGER.warnf("Max warehouses per product per store exceeded: Store=%d, Product=%d", 
                exception.getStoreId(), exception.getProductId());
        
        DetailedErrorResponse errorResponse = new DetailedErrorResponse(
                "MAX_WAREHOUSES_PER_PRODUCT_PER_STORE",
                exception.getMessage(),
                exception.getStoreId(),
                exception.getProductId(),
                exception.getMaxAllowed()
        );
        
        return Response.status(Response.Status.CONFLICT)
                .entity(errorResponse)
                .build();
    }
    
    public static class DetailedErrorResponse {
        public String code;
        public String message;
        public Long storeId;
        public Long productId;
        public int maxAllowed;
        
        public DetailedErrorResponse(String code, String message, Long storeId, Long productId, int maxAllowed) {
            this.code = code;
            this.message = message;
            this.storeId = storeId;
            this.productId = productId;
            this.maxAllowed = maxAllowed;
        }
    }
}
