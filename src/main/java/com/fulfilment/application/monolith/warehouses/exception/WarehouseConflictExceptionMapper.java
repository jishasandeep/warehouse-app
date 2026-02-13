package com.fulfilment.application.monolith.warehouses.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class WarehouseConflictExceptionMapper
    implements ExceptionMapper<WarehouseConflictException> {

  @Override
  public Response toResponse(WarehouseConflictException ex) {
    ErrorResponse error = new ErrorResponse(
        "WAREHOUSE_CONFLICT",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(Response.Status.CONFLICT)
        .entity(error)
        .build();
  }
}
