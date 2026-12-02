package com.hitokuchi.post.dto;

import java.util.List;

public record TimelineResponse(List<PostResponse> posts, int page, int size, boolean hasNext) {}
