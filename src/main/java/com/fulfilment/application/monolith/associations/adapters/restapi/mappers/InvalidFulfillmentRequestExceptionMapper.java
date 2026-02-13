package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import com.aayushatharva.brotli4j.common.annotations.Local;
import com.fulfilment.application.monolith.associations.domain.exceptions.InvalidFulfillmentRequestException;
import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

@Provider
public class InvalidFulfillmentRequestExceptionMapper implements ExceptionMapper<InvalidFulfillmentRequestException> {
    
    private static final Logger LOGGER = Logger.getLogger(InvalidFulfillmentRequestExceptionMapper.class);
    
    @Override
    public Response toResponse(InvalidFulfillmentRequestException exception) {
        LOGGER.warnf("Invalid fulfillment request: %s", exception.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
                "INVALID_REQUEST",
                exception.getMessage(),
                LocalDateTime.now()
        );
        
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorResponse)
                .build();
    }
    
    
}
