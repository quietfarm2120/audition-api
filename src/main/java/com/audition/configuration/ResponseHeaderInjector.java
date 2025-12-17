package com.audition.configuration;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ResponseHeaderInjector implements HandlerInterceptor {

  @Autowired(required = false)
  private Tracer tracer;

  // Inject openTelemetry trace and span Ids in the response headers.
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String traceId = null;
    String spanId = null;

    if (tracer != null) {
      Span current = tracer.currentSpan();
      if (current != null && current.context() != null) {
        try {
          traceId = current.context().traceId();
          spanId = current.context().spanId();
        } catch (Exception ignored) {
        }
      }
    }

    // fallback to MDC if available (logging may have populated these)
    if (traceId == null) {
      traceId = MDC.get("traceId");
    }
    if (spanId == null) {
      spanId = MDC.get("spanId");
    }

    if (traceId != null) {
      response.setHeader("traceId", traceId);
    }
    if (spanId != null) {
      response.setHeader("spanId", spanId);
    }

    return true;
  }

  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
    // nothing to do here
  }


  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    // nothing to do here
  }
}
