package com.fulfilment.application.monolith.products.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class ProductNotFoundExceptionMapper
        implements ExceptionMapper<ProductNotFoundException> {

    @Override
    public Response toResponse(ProductNotFoundException ex) {

        ErrorResponse error = new ErrorResponse(
                "PRODUCT_NOT_FOUND",
                ex.getMessage(),
                LocalDateTime.now()
        );

        return Response.status(Response.Status.NOT_FOUND)
                .entity(error)
                .build();
    }
}
