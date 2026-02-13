package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import com.fulfilment.application.monolith.associations.domain.exceptions.FulfillmentConstraintException;
import com.fulfilment.application.monolith.common.exception.ErrorResponse;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

import org.jboss.logging.Logger;

@Provider
public class FulfillmentConstraintExceptionMapper implements ExceptionMapper<FulfillmentConstraintException> {
    
    private static final Logger LOGGER = Logger.getLogger(FulfillmentConstraintExceptionMapper.class);
    
    @Override
    public Response toResponse(FulfillmentConstraintException exception) {
        LOGGER.warnf("Fulfillment constraint violation: %s", exception.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
                "CONSTRAINT_VIOLATION",
                exception.getMessage(),
                LocalDateTime.now()
        );
        
        return Response.status(Response.Status.CONFLICT)
                .entity(errorResponse)
                .build();
    }
    
    
}
