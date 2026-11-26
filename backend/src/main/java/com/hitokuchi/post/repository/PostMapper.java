package com.hitokuchi.post.repository;

import com.hitokuchi.post.domain.Post;
import java.util.Optional;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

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
}
