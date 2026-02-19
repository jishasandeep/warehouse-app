package com.fulfilment.application.monolith.associations.adapters.restapi.mappers;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.associations.domain.exceptions.MaxProductsPerWarehouseException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaxProductsPerWarehouseExceptionMapperTest {

  private MaxProductsPerWarehouseExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new MaxProductsPerWarehouseExceptionMapper();
  }

  @Test
  void testMapMaxProductsPerWarehouseException_StatusCode() {
    MaxProductsPerWarehouseException exception =
        new MaxProductsPerWarehouseException("MWH.001", 50, 50);

    Response response = mapper.toResponse(exception);

    assertEquals(409, response.getStatus());
  }

  @Test
  void testMapMaxProductsPerWarehouseException_ResponseEntity() {
    MaxProductsPerWarehouseException exception =
        new MaxProductsPerWarehouseException("MWH.001", 50, 50);

    Response response = mapper.toResponse(exception);
    MaxProductsPerWarehouseExceptionMapper.DetailedErrorResponse errorResponse =
        (MaxProductsPerWarehouseExceptionMapper.DetailedErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("MAX_PRODUCTS_PER_WAREHOUSE", errorResponse.code);
    assertEquals("MWH.001", errorResponse.warehouseBusinessUnitCode);
    assertEquals(50, errorResponse.currentCount);
    assertEquals(50, errorResponse.maxAllowed);
  }

  @Test
  void testMapMaxProductsPerWarehouseException_ConflictStatus() {
    MaxProductsPerWarehouseException exception =
        new MaxProductsPerWarehouseException("MWH.002", 10, 10);

    Response response = mapper.toResponse(exception);

    assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
  }

  @Test
  void testMapMaxProductsPerWarehouseException_VariousScenarios() {
    String[] warehouses = {"MWH.001", "MWH.999", "MWH.STORAGE"};
    int[] counts = {50, 10, 25};

    for (int i = 0; i < warehouses.length; i++) {
      MaxProductsPerWarehouseException exception =
          new MaxProductsPerWarehouseException(warehouses[i], counts[i], counts[i]);
      Response response = mapper.toResponse(exception);
      MaxProductsPerWarehouseExceptionMapper.DetailedErrorResponse errorResponse =
          (MaxProductsPerWarehouseExceptionMapper.DetailedErrorResponse) response.getEntity();

      assertEquals("MAX_PRODUCTS_PER_WAREHOUSE", errorResponse.code);
      assertEquals(warehouses[i], errorResponse.warehouseBusinessUnitCode);
      assertEquals(counts[i], errorResponse.currentCount);
    }
  }
}
