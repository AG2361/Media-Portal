package com.example.mediaportal.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CommentResponse(
        String id,
        String parentId,
        String author,
        String text,
        Map<String, Object> metadata,
        Instant createdAt,
        List<CommentResponse> replies
) {
}
