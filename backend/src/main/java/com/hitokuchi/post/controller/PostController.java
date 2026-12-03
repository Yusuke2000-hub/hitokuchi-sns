package com.hitokuchi.post.controller;

import com.hitokuchi.post.dto.CreatePostRequest;
import com.hitokuchi.post.dto.PostResponse;
import com.hitokuchi.post.dto.TimelineResponse;
import com.hitokuchi.post.dto.UpdatePostRequest;
import com.hitokuchi.post.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostController {

  private final PostService postService;

  public PostController(PostService postService) {
    this.postService = postService;
  }

  @GetMapping
  public TimelineResponse getTimeline(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return postService.getTimeline(page, size);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PostResponse create(
      @AuthenticationPrincipal Long userId,
      @RequestBody @Valid CreatePostRequest request) {
    return postService.create(userId, request);
  }

  @PutMapping("/{id}")
  public PostResponse update(
      @AuthenticationPrincipal Long userId,
      @PathVariable Long id,
      @RequestBody @Valid UpdatePostRequest request) {
    return postService.update(userId, id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(
      @AuthenticationPrincipal Long userId,
      @PathVariable Long id) {
    postService.delete(userId, id);
  }
}
