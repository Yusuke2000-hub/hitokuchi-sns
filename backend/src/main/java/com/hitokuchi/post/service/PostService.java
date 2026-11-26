package com.hitokuchi.post.service;

import com.hitokuchi.post.domain.Post;
import com.hitokuchi.post.dto.CreatePostRequest;
import com.hitokuchi.post.dto.PostResponse;
import com.hitokuchi.post.repository.PostMapper;
import com.hitokuchi.post.repository.PostWithUsername;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

  private final PostMapper postMapper;

  public PostService(PostMapper postMapper) {
    this.postMapper = postMapper;
  }

  @Transactional
  public PostResponse create(Long userId, CreatePostRequest request) {
    Post post = new Post();
    post.setUserId(userId);
    post.setContent(request.content());
    postMapper.insert(post);

    PostWithUsername result =
        postMapper
            .findById(post.getId())
            .orElseThrow(() -> new IllegalStateException("投稿の取得に失敗しました: id=" + post.getId()));

    return new PostResponse(
        result.getId(),
        result.getUserId(),
        result.getUsername(),
        result.getContent(),
        result.getCreatedAt(),
        result.getUpdatedAt());
  }
}
