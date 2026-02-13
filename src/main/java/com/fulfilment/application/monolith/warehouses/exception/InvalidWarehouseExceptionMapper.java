package com.fulfilment.application.monolith.warehouses.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class InvalidWarehouseExceptionMapper implements ExceptionMapper<InvalidWarehouseException> {

  @Override
  public Response toResponse(InvalidWarehouseException ex) {
    ErrorResponse error = new ErrorResponse(
        "INVALID_WAREHOUSE",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(422)
        .entity(error)
        .build();
  }
}
