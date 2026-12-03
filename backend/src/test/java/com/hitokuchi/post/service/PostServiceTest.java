package com.hitokuchi.post.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hitokuchi.common.exception.PostForbiddenException;
import com.hitokuchi.common.exception.PostNotFoundException;
import com.hitokuchi.post.dto.PostResponse;
import com.hitokuchi.post.dto.TimelineResponse;
import com.hitokuchi.post.dto.UpdatePostRequest;
import com.hitokuchi.post.repository.PostMapper;
import com.hitokuchi.post.repository.PostWithUsername;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

  @Mock PostMapper postMapper;

  @InjectMocks PostService postService;

  private PostWithUsername buildRow(long id) {
    PostWithUsername row = new PostWithUsername();
    row.setId(id);
    row.setUserId(1L);
    row.setUsername("alice");
    row.setContent("投稿" + id);
    row.setCreatedAt(LocalDateTime.of(2026, 11, 27, 10, 0, 0));
    row.setUpdatedAt(LocalDateTime.of(2026, 11, 27, 10, 0, 0));
    return row;
  }

  @Test
  void getTimeline_投稿が存在するときpostsリストとhasNextを返す() {
    // size=2 で 3 件返すと hasNext=true になることを確認
    when(postMapper.findTimeline(0, 3)).thenReturn(List.of(buildRow(3), buildRow(2), buildRow(1)));

    TimelineResponse result = postService.getTimeline(0, 2);

    assertThat(result.posts()).hasSize(2);
    assertThat(result.hasNext()).isTrue();
    assertThat(result.page()).isEqualTo(0);
    assertThat(result.size()).isEqualTo(2);
  }

  @Test
  void getTimeline_投稿が0件のとき空リストとhasNextFalseを返す() {
    when(postMapper.findTimeline(0, 21)).thenReturn(List.of());

    TimelineResponse result = postService.getTimeline(0, 20);

    assertThat(result.posts()).isEmpty();
    assertThat(result.hasNext()).isFalse();
  }

  @Test
  void getTimeline_ちょうどsize件のときhasNextFalseを返す() {
    // size=2 でちょうど 2 件（limit+1=3 件要求して 2 件しか返らない）
    when(postMapper.findTimeline(0, 3)).thenReturn(List.of(buildRow(2), buildRow(1)));

    TimelineResponse result = postService.getTimeline(0, 2);

    assertThat(result.posts()).hasSize(2);
    assertThat(result.hasNext()).isFalse();
  }

  @Test
  void getTimeline_size加1件存在するときhasNextTrueを返す() {
    // size=2 で 3 件返ってくる（limit+1=3 件要求して 3 件返る）
    when(postMapper.findTimeline(0, 3)).thenReturn(List.of(buildRow(3), buildRow(2), buildRow(1)));

    TimelineResponse result = postService.getTimeline(0, 2);

    assertThat(result.posts()).hasSize(2);
    assertThat(result.hasNext()).isTrue();
  }

  @Test
  void getTimeline_pageがマイナスのとき0に丸めて処理する() {
    when(postMapper.findTimeline(0, 21)).thenReturn(List.of());

    TimelineResponse result = postService.getTimeline(-1, 20);

    assertThat(result.page()).isEqualTo(0);
  }

  @Test
  void getTimeline_sizeが0のとき1に丸めて処理する() {
    when(postMapper.findTimeline(0, 2)).thenReturn(List.of());

    TimelineResponse result = postService.getTimeline(0, 0);

    assertThat(result.size()).isEqualTo(1);
  }

  @Test
  void getTimeline_sizeが51のとき50に丸めて処理する() {
    List<PostWithUsername> rows = new ArrayList<>();
    for (int i = 1; i <= 51; i++) {
      rows.add(buildRow(i));
    }
    when(postMapper.findTimeline(0, 51)).thenReturn(rows);

    TimelineResponse result = postService.getTimeline(0, 51);

    assertThat(result.size()).isEqualTo(50);
    assertThat(result.posts()).hasSize(50);
  }

  @Test
  void update_自分の投稿を編集するとPostResponseを返す() {
    PostWithUsername existing = buildRow(1);
    LocalDateTime updatedAt = LocalDateTime.of(2026, 12, 3, 12, 0, 0);
    PostWithUsername afterUpdate = buildRow(1);
    afterUpdate.setContent("編集後テキスト");
    afterUpdate.setUpdatedAt(updatedAt);

    when(postMapper.findById(1L))
        .thenReturn(Optional.of(existing))
        .thenReturn(Optional.of(afterUpdate));

    PostResponse result = postService.update(1L, 1L, new UpdatePostRequest("編集後テキスト"));

    assertThat(result.content()).isEqualTo("編集後テキスト");
    assertThat(result.updatedAt()).isEqualTo(updatedAt);
  }

  @Test
  void update_自分の投稿を編集するとpostMapperのupdateが正しいidとcontentで呼ばれる() {
    PostWithUsername existing = buildRow(1);
    when(postMapper.findById(1L))
        .thenReturn(Optional.of(existing))
        .thenReturn(Optional.of(existing));

    postService.update(1L, 1L, new UpdatePostRequest("確認用テキスト"));

    verify(postMapper).update(1L, "確認用テキスト");
  }

  @Test
  void update_存在しない投稿IDでPostNotFoundExceptionをスローする() {
    when(postMapper.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> postService.update(1L, 99L, new UpdatePostRequest("テスト")))
        .isInstanceOf(PostNotFoundException.class);
    verify(postMapper, never()).update(anyLong(), anyString());
  }

  @Test
  void update_他ユーザーの投稿でPostForbiddenExceptionをスローする() {
    PostWithUsername other = buildRow(1);
    other.setUserId(2L);
    when(postMapper.findById(1L)).thenReturn(Optional.of(other));

    assertThatThrownBy(() -> postService.update(1L, 1L, new UpdatePostRequest("テスト")))
        .isInstanceOf(PostForbiddenException.class);
    verify(postMapper, never()).update(anyLong(), anyString());
  }

  @Test
  void delete_自分の投稿を削除するとdeleteが呼ばれる() {
    PostWithUsername existing = buildRow(1);
    when(postMapper.findById(1L)).thenReturn(Optional.of(existing));

    postService.delete(1L, 1L);

    verify(postMapper).delete(1L);
  }

  @Test
  void delete_存在しない投稿IDでPostNotFoundExceptionをスローする() {
    when(postMapper.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> postService.delete(1L, 99L))
        .isInstanceOf(PostNotFoundException.class);
    verify(postMapper, never()).delete(anyLong());
  }

  @Test
  void delete_他ユーザーの投稿でPostForbiddenExceptionをスローする() {
    PostWithUsername other = buildRow(1);
    other.setUserId(2L);
    when(postMapper.findById(1L)).thenReturn(Optional.of(other));

    assertThatThrownBy(() -> postService.delete(1L, 1L))
        .isInstanceOf(PostForbiddenException.class);
    verify(postMapper, never()).delete(anyLong());
  }
}
