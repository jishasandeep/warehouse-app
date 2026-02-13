package com.fulfilment.application.monolith.stores.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class StoreNotFoundExceptionMapper implements ExceptionMapper<StoreNotFoundException> {

  @Override
  public Response toResponse(StoreNotFoundException ex) {
    ErrorResponse error = new ErrorResponse(
        "STORE_NOT_FOUND",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(Response.Status.NOT_FOUND)
        .entity(error)
        .build();
  }
}
