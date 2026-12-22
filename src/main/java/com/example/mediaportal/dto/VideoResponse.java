package com.example.mediaportal.dto;

import java.time.Instant;

public record VideoResponse(
        Long id,
        String title,
        String url,
        int durationSeconds,
        Instant createdAt,
        Instant updatedAt
) {
}