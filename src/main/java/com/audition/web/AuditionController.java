package com.audition.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import com.audition.service.AuditionService;

@RestController
public class AuditionController {

  @Autowired
  AuditionService auditionService;

  @GetMapping(value = "/posts", produces = MediaType.APPLICATION_JSON_VALUE)
  public @ResponseBody List<AuditionPost> getPosts(@RequestParam(name = "title", required = false) String titleFilter, @RequestParam(name = "userId", required = false) String userIdFilter) {
    List<AuditionPost> posts = auditionService.getPosts();

    // filter posts on title and user id if params are present
    List<AuditionPost> filteredPosts = posts.stream().filter(post -> {
      boolean valid = true;

      valid = titleFilter == null || post.getTitle().contains(titleFilter);
      valid = valid && (userIdFilter == null || String.valueOf(post.getUserId()).equals(userIdFilter));

      return valid;
    }).toList();

    return filteredPosts;
  }

  @GetMapping(value = "/posts/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public @ResponseBody AuditionPost getPosts(@PathVariable("id") final String postId) {
    // Validate that post ID is a valid value
    if (!postId.matches("[0-9]+")) {
      throw new HttpClientErrorException(HttpStatusCode.valueOf(400), "Invalid post ID");
    }

    return auditionService.getPostById(postId);
  }

  @GetMapping(value = "/comments/{postId}", produces = MediaType.APPLICATION_JSON_VALUE)
  public @ResponseBody List<AuditionComment> getComments(@PathVariable("postId") final String postId) {
    // Validate that post ID is a valid value
    if (!postId.matches("[0-9]+")) {
      throw new HttpClientErrorException(HttpStatusCode.valueOf(400), "Invalid post ID");
    }

    return auditionService.getComments(postId);
  }

}
