package com.fulfilment.application.monolith.stores.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class StoreNotFoundExceptionMapperTest {

  private StoreNotFoundExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new StoreNotFoundExceptionMapper();
  }

  @Test
  void testMapStoreNotFoundException_StatusCode() {
    StoreNotFoundException exception = new StoreNotFoundException(1L);

    Response response = mapper.toResponse(exception);

    assertEquals(404, response.getStatus());
  }

  @Test
  void testMapStoreNotFoundException_ResponseEntity() {
    StoreNotFoundException exception = new StoreNotFoundException(1L);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("STORE_NOT_FOUND", errorResponse.code());
    assertTrue(errorResponse.message().contains("1"));
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapStoreNotFoundException_TimestampRecent() {
    StoreNotFoundException exception = new StoreNotFoundException(2L);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapStoreNotFoundException_NotFoundStatus() {
    StoreNotFoundException exception = new StoreNotFoundException(999L);

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapStoreNotFoundException_VariousIds() {
    Long[] storeIds = {1L, 999L, 123L};

    for (Long id : storeIds) {
      StoreNotFoundException exception = new StoreNotFoundException(id);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("STORE_NOT_FOUND", errorResponse.code());
      assertTrue(errorResponse.message().contains(id.toString()));
    }
  }
}
