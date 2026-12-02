package com.hitokuchi.post.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hitokuchi.common.exception.GlobalExceptionHandler;
import com.hitokuchi.post.dto.CreatePostRequest;
import com.hitokuchi.post.dto.PostResponse;
import com.hitokuchi.post.dto.TimelineResponse;
import com.hitokuchi.post.service.PostService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class PostControllerTest {

  @Mock PostService postService;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new PostController(postService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();
    // @AuthenticationPrincipal が SecurityContextHolder から userId（Long）を解決できるように設定
    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(1L, null, Collections.emptyList()));
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void getTimeline_正常取得で200とpostsとhasNextを返す() throws Exception {
    LocalDateTime now = LocalDateTime.of(2026, 11, 27, 10, 0, 0);
    PostResponse post = new PostResponse(1L, 1L, "alice", "テスト投稿", now, now);
    when(postService.getTimeline(0, 20))
        .thenReturn(new TimelineResponse(List.of(post), 0, 20, false));

    mockMvc
        .perform(get("/api/posts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.posts[0].id").value(1))
        .andExpect(jsonPath("$.posts[0].username").value("alice"))
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(20))
        .andExpect(jsonPath("$.hasNext").value(false));
  }

  @Test
  void getTimeline_pageとsizeを省略するとデフォルト値で呼ばれる() throws Exception {
    LocalDateTime now = LocalDateTime.of(2026, 11, 27, 10, 0, 0);
    when(postService.getTimeline(0, 20))
        .thenReturn(new TimelineResponse(List.of(), 0, 20, false));

    mockMvc
        .perform(get("/api/posts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(20));
  }

  @Test
  void getTimeline_pageとsizeを指定して呼ばれる() throws Exception {
    when(postService.getTimeline(1, 10))
        .thenReturn(new TimelineResponse(List.of(), 1, 10, false));

    mockMvc
        .perform(get("/api/posts").param("page", "1").param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(1))
        .andExpect(jsonPath("$.size").value(10));
  }

  @Test
  void getTimeline_pageに数字以外を渡すと400を返す() throws Exception {
    mockMvc
        .perform(get("/api/posts").param("page", "abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void create_正常投稿で201とレスポンスフィールドを返す() throws Exception {
    LocalDateTime now = LocalDateTime.of(2026, 11, 27, 10, 0, 0);
    when(postService.create(eq(1L), any(CreatePostRequest.class)))
        .thenReturn(new PostResponse(1L, 1L, "alice", "テスト投稿", now, now));

    mockMvc
        .perform(
            post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"テスト投稿\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.userId").value(1))
        .andExpect(jsonPath("$.username").value("alice"))
        .andExpect(jsonPath("$.content").value("テスト投稿"));
  }

  @Test
  void create_空文字で400を返す() throws Exception {
    mockMvc
        .perform(
            post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.errors[0].field").value("content"));
  }

  @Test
  void create_281文字で400を返す() throws Exception {
    String tooLong = "あ".repeat(281);
    mockMvc
        .perform(
            post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"" + tooLong + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.errors[0].field").value("content"));
  }
}
