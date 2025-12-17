package com.audition.common.logging;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LoggingInterceptor implements ClientHttpRequestInterceptor {

  @Override
  public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
    logRequest(request, body); // Log request details
    ClientHttpResponse response = execution.execute(request, body); // Execute the request
    ClientHttpResponse bufferedResponse = new BufferingClientHttpResponseWrapper(response); // Wrap
                                                                                            // the
                                                                                            // response
    logResponse(bufferedResponse); // Log response details
    return bufferedResponse; // Return the wrapped response
  }

  private void logRequest(HttpRequest request, byte[] body) throws IOException {
    // Log details of the HTTP request
    log.info("Request URI: {}", request.getURI());
    log.info("Request Method: {}", request.getMethod());
    log.info("Request Headers: {}", request.getHeaders());
    log.info("Request Body: {}", new String(body, StandardCharsets.UTF_8));
  }

  private void logResponse(ClientHttpResponse response) throws IOException {
    // Read and log the response body
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
      String responseBody = reader.lines().collect(Collectors.joining("\n"));
      log.info("Response Status Code: {}", response.getStatusCode());
      log.info("Response Headers: {}", response.getHeaders());
      log.info("Response Body: {}", responseBody);
    }
  }
}
