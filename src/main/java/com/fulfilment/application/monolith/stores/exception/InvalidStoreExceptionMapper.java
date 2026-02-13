package com.fulfilment.application.monolith.stores.exception;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;

@Provider
public class InvalidStoreExceptionMapper implements ExceptionMapper<InvalidStoreException> {

  @Override
  public Response toResponse(InvalidStoreException ex) {
    ErrorResponse error = new ErrorResponse(
        "INVALID_STORE",
        ex.getMessage(),
        LocalDateTime.now());

    return Response.status(422)
        .entity(error)
        .build();
  }
}
