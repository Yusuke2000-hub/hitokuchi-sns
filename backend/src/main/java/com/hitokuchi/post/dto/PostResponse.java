package com.hitokuchi.post.dto;

import com.hitokuchi.post.domain.Post;
import java.time.LocalDateTime;

public record PostResponse(
    Long id,
    Long userId,
    String username,
    String content,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static PostResponse of(Post post, String username) {
    return new PostResponse(
        post.getId(),
        post.getUserId(),
        username,
        post.getContent(),
        post.getCreatedAt(),
        post.getUpdatedAt());
  }
}
