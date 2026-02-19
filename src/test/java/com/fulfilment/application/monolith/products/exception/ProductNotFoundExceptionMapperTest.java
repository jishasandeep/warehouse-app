package com.fulfilment.application.monolith.products.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class ProductNotFoundExceptionMapperTest {

  private ProductNotFoundExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new ProductNotFoundExceptionMapper();
  }

  @Test
  void testMapProductNotFoundException_StatusCode() {
    ProductNotFoundException exception = new ProductNotFoundException(1L);

    Response response = mapper.toResponse(exception);

    assertEquals(404, response.getStatus());
  }

  @Test
  void testMapProductNotFoundException_ResponseEntity() {
    ProductNotFoundException exception = new ProductNotFoundException(1L);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("PRODUCT_NOT_FOUND", errorResponse.code());
    assertTrue(errorResponse.message().contains("1"));
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapProductNotFoundException_TimestampRecent() {
    ProductNotFoundException exception = new ProductNotFoundException(2L);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapProductNotFoundException_NotFoundStatus() {
    ProductNotFoundException exception = new ProductNotFoundException(999L);

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapProductNotFoundException_VariousIds() {
    Long[] productIds = {1L, 999L, 123L};

    for (Long id : productIds) {
      ProductNotFoundException exception = new ProductNotFoundException(id);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("PRODUCT_NOT_FOUND", errorResponse.code());
      assertTrue(errorResponse.message().contains(id.toString()));
    }
  }
}
