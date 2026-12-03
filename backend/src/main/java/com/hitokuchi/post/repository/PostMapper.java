package com.hitokuchi.post.repository;

import com.hitokuchi.post.domain.Post;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PostMapper {

  @Insert(
      "INSERT INTO posts (user_id, content) VALUES (#{userId}, #{content})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Post post);

  @Select(
      "SELECT p.*, u.username"
          + " FROM posts p"
          + " JOIN users u ON u.id = p.user_id"
          + " WHERE p.id = #{id}")
  Optional<PostWithUsername> findById(Long id);

  @Select(
      "SELECT p.*, u.username"
          + " FROM posts p"
          + " JOIN users u ON u.id = p.user_id"
          + " ORDER BY p.created_at DESC, p.id DESC"
          + " LIMIT #{limit} OFFSET #{offset}")
  List<PostWithUsername> findTimeline(@Param("offset") int offset, @Param("limit") int limit);

  @Update("UPDATE posts SET content = #{content}, updated_at = NOW() WHERE id = #{id}")
  void update(@Param("id") Long id, @Param("content") String content);

  @Delete("DELETE FROM posts WHERE id = #{id}")
  void delete(Long id);
}
