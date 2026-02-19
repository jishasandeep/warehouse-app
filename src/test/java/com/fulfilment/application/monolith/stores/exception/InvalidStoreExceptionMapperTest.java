package com.fulfilment.application.monolith.stores.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class InvalidStoreExceptionMapperTest {

  private InvalidStoreExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new InvalidStoreExceptionMapper();
  }

  @Test
  void testMapInvalidStoreException_StatusCode() {
    InvalidStoreException exception = new InvalidStoreException("Store name cannot be empty");

    Response response = mapper.toResponse(exception);

    assertEquals(422, response.getStatus());
  }

  @Test
  void testMapInvalidStoreException_ResponseEntity() {
    InvalidStoreException exception = new InvalidStoreException("Store name cannot be empty");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("INVALID_STORE", errorResponse.code());
    assertEquals("Store name cannot be empty", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapInvalidStoreException_TimestampRecent() {
    InvalidStoreException exception = new InvalidStoreException("Invalid store data");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapInvalidStoreException_VariousMessages() {
    String[] messages = {
        "Store name cannot be empty",
        "Invalid store location",
        "Store code format invalid"
    };

    for (String message : messages) {
      InvalidStoreException exception = new InvalidStoreException(message);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("INVALID_STORE", errorResponse.code());
      assertEquals(message, errorResponse.message());
    }
  }
}
