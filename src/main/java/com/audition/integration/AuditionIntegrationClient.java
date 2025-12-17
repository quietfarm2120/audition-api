package com.audition.integration;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.audition.common.exception.SystemException;
import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;

import io.opentelemetry.instrumentation.annotations.WithSpan;

@Component
public class AuditionIntegrationClient {

  @Value("${api.base.url}")
  private String apiBaseUrl;

  @Autowired
  private RestTemplate restTemplate;

  @WithSpan
  public List<AuditionPost> getPosts() {
    ResponseEntity<List<AuditionPost>> response = restTemplate.exchange(apiBaseUrl + "/posts", HttpMethod.GET, HttpEntity.EMPTY, new ParameterizedTypeReference<List<AuditionPost>>() {});

    return response.getBody();
  }

  @WithSpan
  public AuditionPost getPostById(final String id) {
    try {
      AuditionPost auditionPost = restTemplate.getForObject(apiBaseUrl + "/posts/" + id, AuditionPost.class);
      return auditionPost;
    } catch (final HttpClientErrorException e) {
      if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
        throw new SystemException("Cannot find a Post with id " + id, "Resource Not Found", 404);
      } else {
        throw new SystemException(e.getMessage(), e.getStatusCode().value(), e);
      }
    }
  }

  @WithSpan
  public List<AuditionComment> getComments(String postId) {
    // Call is equivalent to https://jsonplaceholder.typicode.com/comments?postId={postId}
    ResponseEntity<List<AuditionComment>> response =
        restTemplate.exchange(apiBaseUrl + "/posts/" + postId + "/comments", HttpMethod.GET, HttpEntity.EMPTY, new ParameterizedTypeReference<List<AuditionComment>>() {});

    return response.getBody();
  }

}
