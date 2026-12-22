package com.example.mediaportal.dto;

import java.time.Instant;

public record ArticleResponse(
        Long id,
        String title,
        String body,
        String author,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt
) {
}