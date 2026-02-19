package com.fulfilment.application.monolith.warehouses.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class WarehouseNotFoundExceptionMapperTest {

  private WarehouseNotFoundExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new WarehouseNotFoundExceptionMapper();
  }

  @Test
  void testMapWarehouseNotFoundException_StatusCode() {
    WarehouseNotFoundException exception = new WarehouseNotFoundException("MWH.001");

    Response response = mapper.toResponse(exception);

    assertEquals(404, response.getStatus());
  }

  @Test
  void testMapWarehouseNotFoundException_ResponseEntity() {
    WarehouseNotFoundException exception = new WarehouseNotFoundException("MWH.001");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("WAREHOUSE_NOT_FOUND", errorResponse.code());
    assertTrue(errorResponse.message().contains("MWH.001"));
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapWarehouseNotFoundException_TimestampRecent() {
    WarehouseNotFoundException exception = new WarehouseNotFoundException("MWH.002");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapWarehouseNotFoundException_VariousCodes() {
    String[] codes = {"MWH.001", "MWH.999", "MWH.TEST"};

    for (String code : codes) {
      WarehouseNotFoundException exception = new WarehouseNotFoundException(code);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("WAREHOUSE_NOT_FOUND", errorResponse.code());
      assertTrue(errorResponse.message().contains(code));
    }
  }

  @Test
  void testMapWarehouseNotFoundException_NotFoundStatus() {
    WarehouseNotFoundException exception = new WarehouseNotFoundException("MWH.501");

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
  }
}
