package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.exceptions.InvalidFulfillmentRequestException;
import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class InvalidFulfillmentRequestExceptionMapperTest {

  private InvalidFulfillmentRequestExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new InvalidFulfillmentRequestExceptionMapper();
  }

  @Test
  void testMapInvalidFulfillmentRequestException_StatusCode() {
    InvalidFulfillmentRequestException exception =
        new InvalidFulfillmentRequestException("Store ID is required");

    Response response = mapper.toResponse(exception);

    assertEquals(400, response.getStatus());
  }

  @Test
  void testMapInvalidFulfillmentRequestException_ResponseEntity() {
    InvalidFulfillmentRequestException exception =
        new InvalidFulfillmentRequestException("Store ID is required");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("INVALID_REQUEST", errorResponse.code());
    assertEquals("Store ID is required", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapInvalidFulfillmentRequestException_BadRequestStatus() {
    InvalidFulfillmentRequestException exception =
        new InvalidFulfillmentRequestException("Invalid data");

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapInvalidFulfillmentRequestException_TimestampRecent() {
    InvalidFulfillmentRequestException exception =
        new InvalidFulfillmentRequestException("Product required");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapInvalidFulfillmentRequestException_VariousMessages() {
    String[] messages = {
        "Store ID is required",
        "Product ID is required",
        "Warehouse list cannot be empty"
    };

    for (String message : messages) {
      InvalidFulfillmentRequestException exception =
          new InvalidFulfillmentRequestException(message);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("INVALID_REQUEST", errorResponse.code());
      assertEquals(message, errorResponse.message());
    }
  }
}
