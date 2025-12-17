package com.audition.web;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.audition.common.logging.AuditionLogger;
import com.audition.common.logging.LoggingInterceptor;
import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import com.audition.service.AuditionService;

@WebMvcTest(AuditionController.class)
public class AuditionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AuditionService auditionService;
  
  @MockitoBean
  private AuditionLogger auditionLogger;
  
  @MockitoBean
  private LoggingInterceptor loggingInterceptor;

  @Test
  void getPosts_noFilters_returnsAllPosts() throws Exception {
    AuditionPost p1 = new AuditionPost();
    p1.setId(1);
    p1.setUserId(1);
    p1.setTitle("Title 1");
    p1.setBody("Body 1");

    AuditionPost p2 = new AuditionPost();
    p2.setId(2);
    p2.setUserId(2);
    p2.setTitle("Another Title");
    p2.setBody("Body 2");

    List<AuditionPost> posts = Arrays.asList(p1, p2);

    when(auditionService.getPosts()).thenReturn(posts);

    mockMvc.perform(get("/posts").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].title").value("Title 1"))
        .andExpect(jsonPath("$[1].title").value("Another Title"));
  }

  @Test
  void getPosts_withTitleFilter_returnsFiltered() throws Exception {
    AuditionPost p1 = new AuditionPost();
    p1.setId(1);
    p1.setUserId(1);
    p1.setTitle("Hello Match");
    p1.setBody("Body 1");

    AuditionPost p2 = new AuditionPost();
    p2.setId(2);
    p2.setUserId(2);
    p2.setTitle("Nope");
    p2.setBody("Body 2");

    when(auditionService.getPosts()).thenReturn(Arrays.asList(p1, p2));

    mockMvc.perform(get("/posts").param("title", "Match").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].title").value("Hello Match"));
  }

  @Test
  void getPosts_withUserIdFilter_returnsFiltered() throws Exception {
    AuditionPost p1 = new AuditionPost();
    p1.setId(1);
    p1.setUserId(1);
    p1.setTitle("Title 1");
    p1.setBody("Body 1");

    AuditionPost p2 = new AuditionPost();
    p2.setId(2);
    p2.setUserId(2);
    p2.setTitle("Title 2");
    p2.setBody("Body 2");

    when(auditionService.getPosts()).thenReturn(Arrays.asList(p1, p2));

    mockMvc.perform(get("/posts").param("userId", "1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].userId").value(1));
  }

  @Test
  void getPostById_valid_returnsPost() throws Exception {
    AuditionPost p = new AuditionPost();
    p.setId(1);
    p.setUserId(1);
    p.setTitle("Title 1");
    p.setBody("Body 1");

    when(auditionService.getPostById("1")).thenReturn(p);

    mockMvc.perform(get("/posts/1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Title 1"));
  }

  @Test
  void getPostById_invalidId_returnsBadRequest() throws Exception {
    mockMvc.perform(get("/posts/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getComments_valid_returnsComments() throws Exception {
    AuditionComment c1 = new AuditionComment();
    c1.setId(1);
    c1.setPostId(1);
    c1.setName("Commenter");
    c1.setEmail("a@b.com");
    c1.setBody("Nice");

    AuditionComment c2 = new AuditionComment();
    c2.setId(2);
    c2.setPostId(1);
    c2.setName("Other");
    c2.setEmail("x@y.com");
    c2.setBody("Good");

    when(auditionService.getComments("1")).thenReturn(Arrays.asList(c1, c2));

    mockMvc.perform(get("/comments/1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].body").value("Nice"));
  }

  @Test
  void getComments_invalidId_returnsBadRequest() throws Exception {
    mockMvc.perform(get("/comments/abc").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());
  }
}
