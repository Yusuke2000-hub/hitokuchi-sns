package com.hitokuchi.common.exception;

public class PostForbiddenException extends RuntimeException {

  public PostForbiddenException() {
    super("この投稿を操作する権限がありません");
  }
}
