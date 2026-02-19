package com.fulfilment.application.monolith.products.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class InvalidProductExceptionMapperTest {

  private InvalidProductExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new InvalidProductExceptionMapper();
  }

  @Test
  void testMapInvalidProductException_StatusCode() {
    InvalidProductException exception = new InvalidProductException("Product price cannot be negative");

    Response response = mapper.toResponse(exception);

    assertEquals(422, response.getStatus());
  }

  @Test
  void testMapInvalidProductException_ResponseEntity() {
    InvalidProductException exception = new InvalidProductException("Product price cannot be negative");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("INVALID_PRODUCT", errorResponse.code());
    assertEquals("Product price cannot be negative", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapInvalidProductException_TimestampRecent() {
    InvalidProductException exception = new InvalidProductException("Invalid product data");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapInvalidProductException_VariousMessages() {
    String[] messages = {
        "Product price cannot be negative",
        "Product name is required",
        "Product quantity must be positive"
    };

    for (String message : messages) {
      InvalidProductException exception = new InvalidProductException(message);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("INVALID_PRODUCT", errorResponse.code());
      assertEquals(message, errorResponse.message());
    }
  }
}
