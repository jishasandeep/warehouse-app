package com.fulfilment.application.monolith.products.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class InvalidProductExceptionMapper
        implements ExceptionMapper<InvalidProductException> {

    @Override
    public Response toResponse(InvalidProductException ex) {

        ErrorResponse error = new ErrorResponse(
                "INVALID_PRODUCT",
                ex.getMessage(),
                LocalDateTime.now()
        );

        return Response.status(422)
                .entity(error)
                .build();
    }
}
