package com.fulfilment.application.monolith.warehouses.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class LocationNotFoundExceptionMapper implements ExceptionMapper<LocationNotFoundException> {

  @Override
  public Response toResponse(LocationNotFoundException ex) {
    ErrorResponse error = new ErrorResponse(
        "LOCATION_NOT_FOUND",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(Response.Status.NOT_FOUND)
        .entity(error)
        .build();
  }
}
