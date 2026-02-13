package com.fulfilment.application.monolith.warehouses.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class WarehouseNotFoundExceptionMapper implements ExceptionMapper<WarehouseNotFoundException> {

  @Override
  public Response toResponse(WarehouseNotFoundException ex) {
    ErrorResponse error = new ErrorResponse(
        "WAREHOUSE_NOT_FOUND",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(Response.Status.NOT_FOUND)
        .entity(error)
        .build();
  }
}
