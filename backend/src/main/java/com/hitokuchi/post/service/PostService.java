package com.hitokuchi.post.service;

import com.hitokuchi.common.exception.PostForbiddenException;
import com.hitokuchi.common.exception.PostNotFoundException;
import com.hitokuchi.post.domain.Post;
import com.hitokuchi.post.dto.CreatePostRequest;
import com.hitokuchi.post.dto.PostResponse;
import com.hitokuchi.post.dto.TimelineResponse;
import com.hitokuchi.post.dto.UpdatePostRequest;
import com.hitokuchi.post.repository.PostMapper;
import com.hitokuchi.post.repository.PostWithUsername;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

  private static final int MIN_SIZE = 1;
  private static final int MAX_SIZE = 50;
  private static final int DEFAULT_SIZE = 20;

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

  @Transactional
  public PostResponse update(Long userId, Long postId, UpdatePostRequest request) {
    PostWithUsername existing =
        postMapper.findById(postId).orElseThrow(() -> new PostNotFoundException(postId));
    if (!existing.getUserId().equals(userId)) {
      throw new PostForbiddenException();
    }
    postMapper.update(postId, request.content());
    PostWithUsername updated =
        postMapper
            .findById(postId)
            .orElseThrow(() -> new IllegalStateException("投稿の再取得に失敗しました: id=" + postId));
    return new PostResponse(
        updated.getId(),
        updated.getUserId(),
        updated.getUsername(),
        updated.getContent(),
        updated.getCreatedAt(),
        updated.getUpdatedAt());
  }

  @Transactional
  public void delete(Long userId, Long postId) {
    PostWithUsername existing =
        postMapper.findById(postId).orElseThrow(() -> new PostNotFoundException(postId));
    if (!existing.getUserId().equals(userId)) {
      throw new PostForbiddenException();
    }
    postMapper.delete(postId);
  }

  @Transactional(readOnly = true)
  public TimelineResponse getTimeline(int page, int size) {
    int normalizedPage = Math.max(0, page);
    int normalizedSize = Math.min(MAX_SIZE, Math.max(MIN_SIZE, size));

    int offset = normalizedPage * normalizedSize;
    // hasNext 判定のために 1 件多く取得する
    List<PostWithUsername> rows = postMapper.findTimeline(offset, normalizedSize + 1);

    boolean hasNext = rows.size() > normalizedSize;
    List<PostResponse> posts =
        rows.stream()
            .limit(normalizedSize)
            .map(
                r ->
                    new PostResponse(
                        r.getId(),
                        r.getUserId(),
                        r.getUsername(),
                        r.getContent(),
                        r.getCreatedAt(),
                        r.getUpdatedAt()))
            .toList();

    return new TimelineResponse(posts, normalizedPage, normalizedSize, hasNext);
  }
}
