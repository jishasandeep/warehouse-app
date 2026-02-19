package com.fulfilment.application.monolith.warehouses.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class InvalidWarehouseExceptionMapperTest {

  private InvalidWarehouseExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new InvalidWarehouseExceptionMapper();
  }

  @Test
  void testMapInvalidWarehouseException_StatusCode() {
    InvalidWarehouseException exception = new InvalidWarehouseException("Capacity exceeds maximum");

    Response response = mapper.toResponse(exception);

    assertEquals(422, response.getStatus());
  }

  @Test
  void testMapInvalidWarehouseException_ResponseEntity() {
    InvalidWarehouseException exception = new InvalidWarehouseException("Capacity exceeds maximum");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("INVALID_WAREHOUSE", errorResponse.code());
    assertEquals("Capacity exceeds maximum", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapInvalidWarehouseException_TimestampRecent() {
    InvalidWarehouseException exception = new InvalidWarehouseException("Capacity exceeds maximum");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapInvalidWarehouseException_DifferentMessages() {
    String message = "Stock cannot be negative";
    InvalidWarehouseException exception = new InvalidWarehouseException(message);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INVALID_WAREHOUSE", errorResponse.code());
    assertEquals(message, errorResponse.message());
  }

  @Test
  void testMapInvalidWarehouseException_MultipleInstances() {
    InvalidWarehouseException exception1 = new InvalidWarehouseException("Error 1");
    InvalidWarehouseException exception2 = new InvalidWarehouseException("Error 2");

    Response response1 = mapper.toResponse(exception1);
    Response response2 = mapper.toResponse(exception2);

    ErrorResponse error1 = (ErrorResponse) response1.getEntity();
    ErrorResponse error2 = (ErrorResponse) response2.getEntity();

    assertEquals("Error 1", error1.message());
    assertEquals("Error 2", error2.message());
  }
}
