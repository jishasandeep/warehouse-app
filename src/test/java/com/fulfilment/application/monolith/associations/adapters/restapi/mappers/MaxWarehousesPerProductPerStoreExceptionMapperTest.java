package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxWarehousesPerProductPerStoreException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaxWarehousesPerProductPerStoreExceptionMapperTest {

  private MaxWarehousesPerProductPerStoreExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new MaxWarehousesPerProductPerStoreExceptionMapper();
  }

  @Test
  void testMapMaxWarehousesPerProductPerStoreException_StatusCode() {
    MaxWarehousesPerProductPerStoreException exception =
        new MaxWarehousesPerProductPerStoreException(1L, 2L, 3);

    Response response = mapper.toResponse(exception);

    assertEquals(409, response.getStatus());
  }

  @Test
  void testMapMaxWarehousesPerProductPerStoreException_ResponseEntity() {
    MaxWarehousesPerProductPerStoreException exception =
        new MaxWarehousesPerProductPerStoreException(1L, 2L, 3);

    Response response = mapper.toResponse(exception);
    MaxWarehousesPerProductPerStoreExceptionMapper.DetailedErrorResponse errorResponse =
        (MaxWarehousesPerProductPerStoreExceptionMapper.DetailedErrorResponse)
            response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("MAX_WAREHOUSES_PER_PRODUCT_PER_STORE", errorResponse.code);
    assertEquals(1L, errorResponse.storeId);
    assertEquals(2L, errorResponse.productId);
    assertEquals(3, errorResponse.maxAllowed);
  }

  @Test
  void testMapMaxWarehousesPerProductPerStoreException_ConflictStatus() {
    MaxWarehousesPerProductPerStoreException exception =
        new MaxWarehousesPerProductPerStoreException(5L, 10L, 2);

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapMaxWarehousesPerProductPerStoreException_VariousScenarios() {
    long[][] scenarios = {{1L, 2L, 3}, {5L, 10L, 2}, {100L, 200L, 5}};

    for (long[] scenario : scenarios) {
      MaxWarehousesPerProductPerStoreException exception =
          new MaxWarehousesPerProductPerStoreException(
              scenario[0], scenario[1], (int) scenario[2]);
      Response response = mapper.toResponse(exception);
      MaxWarehousesPerProductPerStoreExceptionMapper.DetailedErrorResponse errorResponse =
          (MaxWarehousesPerProductPerStoreExceptionMapper.DetailedErrorResponse)
              response.getEntity();

      assertEquals("MAX_WAREHOUSES_PER_PRODUCT_PER_STORE", errorResponse.code);
      assertEquals(scenario[0], errorResponse.storeId);
      assertEquals(scenario[1], errorResponse.productId);
    }
  }
}
