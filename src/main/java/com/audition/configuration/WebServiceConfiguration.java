package com.audition.configuration;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import com.audition.common.logging.LoggingInterceptor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;


@Configuration
public class WebServiceConfiguration implements WebMvcConfigurer {

  private static final String YEAR_MONTH_DAY_PATTERN = "yyyy-MM-dd";

  @Autowired
  private ResponseHeaderInjector responseHeaderInjector;

  @Bean
  public ObjectMapper objectMapper() {
    final ObjectMapper objectMapper = new ObjectMapper();

    // 1. allows for date format as yyyy-MM-dd
    objectMapper.setDateFormat(new SimpleDateFormat(YEAR_MONTH_DAY_PATTERN));
    // 2. Does not fail on unknown properties
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    // 3. maps to camelCase
    objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE);
    // 4. Does not include null values or empty values
    objectMapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
    objectMapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_EMPTY);
    // 5. does not write dates as timestamps.
    objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    return objectMapper;
  }

  @Bean
  public RestTemplate restTemplate(ObjectMapper objectMapper, LoggingInterceptor loggingInterceptor) {
    final RestTemplate restTemplate = new RestTemplate(new BufferingClientHttpRequestFactory(createClientFactory()));
    // use object mapper
    restTemplate.getMessageConverters().removeIf(converter -> converter.getClass().getSimpleName().equals("MappingJackson2HttpMessageConverter"));
    restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter(objectMapper));

    // use logging interceptor that logs request/response for rest template calls.
    restTemplate.getInterceptors().add(loggingInterceptor);

    return restTemplate;
  }

  private SimpleClientHttpRequestFactory createClientFactory() {
    final SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    return requestFactory;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    // register interceptor for injecting response headers
    registry.addInterceptor(responseHeaderInjector);
  }
}
