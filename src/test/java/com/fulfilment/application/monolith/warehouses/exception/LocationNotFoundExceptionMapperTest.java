package com.fulfilment.application.monolith.warehouses.exception;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.common.exception.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class LocationNotFoundExceptionMapperTest {

  private LocationNotFoundExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new LocationNotFoundExceptionMapper();
  }

  @Test
  void testMapLocationNotFoundException_StatusCode() {
    LocationNotFoundException exception = new LocationNotFoundException("ZWOLLE-001");

    Response response = mapper.toResponse(exception);

    assertEquals(404, response.getStatus());
  }

  @Test
  void testMapLocationNotFoundException_ResponseEntity() {
    LocationNotFoundException exception = new LocationNotFoundException("ZWOLLE-001");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("LOCATION_NOT_FOUND", errorResponse.code());
    assertTrue(errorResponse.message().contains("ZWOLLE-001"));
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapLocationNotFoundException_TimestampRecent() {
    LocationNotFoundException exception = new LocationNotFoundException("AMSTERDAM-001");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapLocationNotFoundException_VariousLocations() {
    String[] locations = {"ZWOLLE-001", "ROTTERDAM-002", "AMSTERDAM-WEST"};

    for (String location : locations) {
      LocationNotFoundException exception = new LocationNotFoundException(location);
      Response response = mapper.toResponse(exception);
      ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

      assertEquals("LOCATION_NOT_FOUND", errorResponse.code());
      assertTrue(errorResponse.message().contains(location));
    }
  }

  @Test
  void testMapLocationNotFoundException_NotFoundStatus() {
    LocationNotFoundException exception = new LocationNotFoundException("INVALID-LOC");

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
  }
}
