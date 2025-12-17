package com.audition.common.logging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.HttpStatus;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggingInterceptorTest {

  @Mock
  private ClientHttpRequestExecution execution;

  @Mock
  private org.springframework.http.HttpRequest request;

  @Mock
  private ClientHttpResponse originalResponse;

  @InjectMocks
  private LoggingInterceptor interceptor;

  private final byte[] requestBody = "request-body".getBytes(StandardCharsets.UTF_8);
  private final byte[] responseBody = "response-body".getBytes(StandardCharsets.UTF_8);

  @BeforeEach
  void setUp() throws Exception {
    lenient().when(request.getURI()).thenReturn(new URI("http://example.com/test"));
    lenient().when(request.getMethod()).thenReturn(HttpMethod.POST);
    HttpHeaders headers = new HttpHeaders();
    headers.add("X-Test", "true");
    lenient().when(request.getHeaders()).thenReturn(headers);

    lenient().when(originalResponse.getBody()).thenReturn(new ByteArrayInputStream(responseBody));
    lenient().when(originalResponse.getStatusCode()).thenReturn(HttpStatus.OK);
    lenient().when(originalResponse.getStatusText()).thenReturn("OK");
    lenient().when(originalResponse.getHeaders()).thenReturn(new HttpHeaders());
  }

  @Test
  void intercept_wrapsResponseAndPreservesBody() throws Exception {
    when(execution.execute(request, requestBody)).thenReturn(originalResponse);

    ClientHttpResponse wrapped = interceptor.intercept(request, requestBody, execution);

    assertNotNull(wrapped, "intercept should not return null");
    // Should be our buffering wrapper so body can be read multiple times
    assertTrue(wrapped instanceof BufferingClientHttpResponseWrapper);

    // Read body from the wrapped response and verify contents
    String body = new String(wrapped.getBody().readAllBytes(), StandardCharsets.UTF_8);
    assertEquals("response-body", body);

    // Ensure execution.execute was invoked with the same request and body
    verify(execution, times(1)).execute(request, requestBody);
  }

  @Test
  void intercept_handlesEmptyBodyAndDoesNotThrow() throws Exception {
    byte[] empty = new byte[0];
    when(execution.execute(request, empty)).thenReturn(originalResponse);

    ClientHttpResponse wrapped = interceptor.intercept(request, empty, execution);
    assertNotNull(wrapped);
    String body = new String(wrapped.getBody().readAllBytes(), StandardCharsets.UTF_8);
    assertEquals("response-body", body);
  }
}
