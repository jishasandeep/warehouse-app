package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxProductsPerWarehouseException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class MaxProductsPerWarehouseExceptionMapper implements ExceptionMapper<MaxProductsPerWarehouseException> {
    
    private static final Logger LOGGER = Logger.getLogger(MaxProductsPerWarehouseExceptionMapper.class);
    
    @Override
    public Response toResponse(MaxProductsPerWarehouseException exception) {
        LOGGER.warnf("Max products per warehouse exceeded: Warehouse=%s, Current=%d, Max=%d", 
                exception.getWarehouseBusinessUnitCode(), exception.getCurrentCount(), exception.getMaxAllowed());
        
        DetailedErrorResponse errorResponse = new DetailedErrorResponse(
                "MAX_PRODUCTS_PER_WAREHOUSE",
                exception.getMessage(),
                exception.getWarehouseBusinessUnitCode(),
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
        public String warehouseBusinessUnitCode;
        public int currentCount;
        public int maxAllowed;
        
        public DetailedErrorResponse(String code, String message, String warehouseBusinessUnitCode, 
                                    int currentCount, int maxAllowed) {
            this.code = code;
            this.message = message;
            this.warehouseBusinessUnitCode = warehouseBusinessUnitCode;
            this.currentCount = currentCount;
            this.maxAllowed = maxAllowed;
        }
    }
}
