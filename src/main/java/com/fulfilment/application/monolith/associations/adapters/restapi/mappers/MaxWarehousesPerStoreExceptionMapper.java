package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerStoreException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class MaxWarehousesPerStoreExceptionMapper implements ExceptionMapper<MaxWarehousesPerStoreException> {
    
    private static final Logger LOGGER = Logger.getLogger(MaxWarehousesPerStoreExceptionMapper.class);
    
    @Override
    public Response toResponse(MaxWarehousesPerStoreException exception) {
        LOGGER.warnf("Max warehouses per store exceeded: Store=%d, Current=%d, Max=%d", 
                exception.getStoreId(), exception.getCurrentCount(), exception.getMaxAllowed());
        
        DetailedErrorResponse errorResponse = new DetailedErrorResponse(
                "MAX_WAREHOUSES_PER_STORE",
                exception.getMessage(),
                exception.getStoreId(),
                exception.getCurrentCount(),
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
        public int currentCount;
        public int maxAllowed;
        
        public DetailedErrorResponse(String code, String message, Long storeId, int currentCount, int maxAllowed) {
            this.code = code;
            this.message = message;
            this.storeId = storeId;
            this.currentCount = currentCount;
            this.maxAllowed = maxAllowed;
        }
    }
}
