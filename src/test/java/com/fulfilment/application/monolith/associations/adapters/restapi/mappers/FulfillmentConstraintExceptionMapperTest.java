package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.exceptions.FulfillmentConstraintException;
import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class FulfillmentConstraintExceptionMapperTest {

  private FulfillmentConstraintExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new FulfillmentConstraintExceptionMapper();
  }

  @Test
  void testMapFulfillmentConstraintException_StatusCode() {
    FulfillmentConstraintException exception =
        new FulfillmentConstraintException("Constraint violated");

    Response response = mapper.toResponse(exception);

    assertEquals(409, response.getStatus());
  }

  @Test
  void testMapFulfillmentConstraintException_ResponseEntity() {
    FulfillmentConstraintException exception =
        new FulfillmentConstraintException("Constraint violated");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("CONSTRAINT_VIOLATION", errorResponse.code());
    assertEquals("Constraint violated", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapFulfillmentConstraintException_ConflictStatus() {
    FulfillmentConstraintException exception =
        new FulfillmentConstraintException("Business rule violated");

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapFulfillmentConstraintException_TimestampRecent() {
    FulfillmentConstraintException exception =
        new FulfillmentConstraintException("Fulfillment cannot proceed");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapFulfillmentConstraintException_VariousMessages() {
    String[] messages = {
        "Max warehouses exceeded",
        "Max products exceeded",
        "Max store warehouses exceeded"
    };

    for (String message : messages) {
      FulfillmentConstraintException exception = new FulfillmentConstraintException(message);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("CONSTRAINT_VIOLATION", errorResponse.code());
      assertEquals(message, errorResponse.message());
    }
  }
}
