package com.example.mediaportal.dto;

import java.time.Instant;
import java.util.List;

public record PodcastResponse(
        Long id,
        String title,
        List<EpisodeResponse> episodes,
        Instant createdAt,
        Instant updatedAt
) {
}