package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerStoreException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaxWarehousesPerStoreExceptionMapperTest {

  private MaxWarehousesPerStoreExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new MaxWarehousesPerStoreExceptionMapper();
  }

  @Test
  void testMapMaxWarehousesPerStoreException_StatusCode() {
    MaxWarehousesPerStoreException exception = new MaxWarehousesPerStoreException(1L, 5, 5);

    Response response = mapper.toResponse(exception);

    assertEquals(409, response.getStatus());
  }

  @Test
  void testMapMaxWarehousesPerStoreException_ResponseEntity() {
    MaxWarehousesPerStoreException exception = new MaxWarehousesPerStoreException(1L, 5, 5);

    Response response = mapper.toResponse(exception);
    MaxWarehousesPerStoreExceptionMapper.DetailedErrorResponse errorResponse =
        (MaxWarehousesPerStoreExceptionMapper.DetailedErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("MAX_WAREHOUSES_PER_STORE", errorResponse.code);
    assertEquals(1L, errorResponse.storeId);
    assertEquals(5, errorResponse.currentCount);
    assertEquals(5, errorResponse.maxAllowed);
  }

  @Test
  void testMapMaxWarehousesPerStoreException_ConflictStatus() {
    MaxWarehousesPerStoreException exception = new MaxWarehousesPerStoreException(2L, 3, 3);

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapMaxWarehousesPerStoreException_VariousScenarios() {
    long[][] scenarios = {{1L, 5, 5}, {2L, 10, 10}, {3L, 3, 3}};

    for (long[] scenario : scenarios) {
      MaxWarehousesPerStoreException exception =
          new MaxWarehousesPerStoreException(scenario[0], (int) scenario[1], (int) scenario[2]);
      Response response = mapper.toResponse(exception);
      MaxWarehousesPerStoreExceptionMapper.DetailedErrorResponse errorResponse =
          (MaxWarehousesPerStoreExceptionMapper.DetailedErrorResponse) response.getEntity();

      assertEquals("MAX_WAREHOUSES_PER_STORE", errorResponse.code);
      assertEquals((long) scenario[0], errorResponse.storeId);
    }
  }
}
