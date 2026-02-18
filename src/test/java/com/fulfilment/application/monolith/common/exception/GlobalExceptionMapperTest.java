package com.fulfilment.application.monolith.common.exception;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

class GlobalExceptionMapperTest {

  private GlobalExceptionMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new GlobalExceptionMapper();
  }

  @Test
  void testMapRuntimeException_StatusCode() {
    RuntimeException exception = new RuntimeException("Test error message");

    Response response = mapper.toResponse(exception);

    assertEquals(500, response.getStatus());
  }

  @Test
  void testMapRuntimeException_ResponseEntity() {
    RuntimeException exception = new RuntimeException("Test error message");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertNotNull(errorResponse);
    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertEquals("Test error message", errorResponse.message());
    assertNotNull(errorResponse.timestamp());
  }

  @Test
  void testMapRuntimeException_TimestampRecent() {
    RuntimeException exception = new RuntimeException("Test error message");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    LocalDateTime beforeCall = LocalDateTime.now().minusSeconds(1);
    LocalDateTime afterCall = LocalDateTime.now().plusSeconds(1);

    assertTrue(errorResponse.timestamp().isAfter(beforeCall));
    assertTrue(errorResponse.timestamp().isBefore(afterCall));
  }

  @Test
  void testMapRuntimeException_NullMessage() {
    RuntimeException exception = new RuntimeException((String) null);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertNull(errorResponse.message());
  }

  @Test
  void testMapRuntimeException_EmptyMessage() {
    RuntimeException exception = new RuntimeException("");

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertEquals("", errorResponse.message());
  }

  @Test
  void testMapRuntimeException_LongMessage() {
    String longMessage = "A".repeat(1000);
    RuntimeException exception = new RuntimeException(longMessage);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertEquals(longMessage, errorResponse.message());
  }

  @Test
  void testMapRuntimeException_SpecialCharactersInMessage() {
    String messageWithSpecialChars = "Error: Invalid input! @#$%^&*() \"quoted\" 'text'";
    RuntimeException exception = new RuntimeException(messageWithSpecialChars);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertEquals(messageWithSpecialChars, errorResponse.message());
  }

  @Test
  void testMapRuntimeException_ContentType() {
    RuntimeException exception = new RuntimeException("Test error");

    Response response = mapper.toResponse(exception);

    assertTrue(
        response.getMediaType().toString().contains("application/json"),
        "Content type should be application/json"
    );
  }

  @Test
  void testMapRuntimeException_MultipleExceptions() {
    RuntimeException exception1 = new RuntimeException("Error 1");
    RuntimeException exception2 = new RuntimeException("Error 2");

    Response response1 = mapper.toResponse(exception1);
    Response response2 = mapper.toResponse(exception2);

    ErrorResponse errorResponse1 = (ErrorResponse) response1.getEntity();
    ErrorResponse errorResponse2 = (ErrorResponse) response2.getEntity();

    assertEquals("Error 1", errorResponse1.message());
    assertEquals("Error 2", errorResponse2.message());
    // Timestamps should be different or very close
    assertNotNull(errorResponse1.timestamp());
    assertNotNull(errorResponse2.timestamp());
  }

  @Test
  void testMapRuntimeException_WithCause() {
    Exception cause = new IllegalArgumentException("Root cause");
    RuntimeException exception = new RuntimeException("Wrapper error", cause);

    Response response = mapper.toResponse(exception);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("Wrapper error", errorResponse.message());
  }

  @Test
  void testMapRuntimeException_NestedRuntimeException() {
    RuntimeException innerException = new RuntimeException("Inner error");
    RuntimeException outerException = new RuntimeException("Outer error", innerException);

    Response response = mapper.toResponse(outerException);
    ErrorResponse errorResponse = (ErrorResponse) response.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse.code());
    assertEquals("Outer error", errorResponse.message());
  }

  @Test
  void testMapRuntimeException_ErrorCodeAlwaysInternalError() {
    RuntimeException exception1 = new RuntimeException("Error 1");
    RuntimeException exception2 = new RuntimeException("Error 2");
    RuntimeException exception3 = new RuntimeException("Error 3");

    Response response1 = mapper.toResponse(exception1);
    Response response2 = mapper.toResponse(exception2);
    Response response3 = mapper.toResponse(exception3);

    ErrorResponse errorResponse1 = (ErrorResponse) response1.getEntity();
    ErrorResponse errorResponse2 = (ErrorResponse) response2.getEntity();
    ErrorResponse errorResponse3 = (ErrorResponse) response3.getEntity();

    assertEquals("INTERNAL_ERROR", errorResponse1.code());
    assertEquals("INTERNAL_ERROR", errorResponse2.code());
    assertEquals("INTERNAL_ERROR", errorResponse3.code());
  }

  @Test
  void testMapRuntimeException_ResponseNotNull() {
    RuntimeException exception = new RuntimeException("Test error");

    Response response = mapper.toResponse(exception);

    assertNotNull(response);
    assertNotNull(response.getEntity());
    assertNotNull(response.getMediaType());
  }
}
