package com.fulfilment.application.monolith.warehouses.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class WarehouseConflictExceptionMapperTest {

  private WarehouseConflictExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new WarehouseConflictExceptionMapper();
  }

  @Test
  void testMapWarehouseConflictException_StatusCode() {
    WarehouseConflictException exception = new WarehouseConflictException("Warehouse already exists");

    Response response = mapper.toResponse(exception);

    assertEquals(409, response.getStatus());
  }

  @Test
  void testMapWarehouseConflictException_ResponseEntity() {
    WarehouseConflictException exception = new WarehouseConflictException("Warehouse already exists");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("WAREHOUSE_CONFLICT", errorResponse.code());
    assertEquals("Warehouse already exists", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapWarehouseConflictException_TimestampRecent() {
    WarehouseConflictException exception = new WarehouseConflictException("Conflict detected");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapWarehouseConflictException_ConflictStatus() {
    WarehouseConflictException exception = new WarehouseConflictException("Data conflict");

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapWarehouseConflictException_VariousMessages() {
    String[] messages = {
        "Warehouse already exists",
        "Business unit code already in use",
        "Cannot replace archived warehouse"
    };

    for (String message : messages) {
      WarehouseConflictException exception = new WarehouseConflictException(message);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("WAREHOUSE_CONFLICT", errorResponse.code());
      assertEquals(message, errorResponse.message());
    }
  }
}
