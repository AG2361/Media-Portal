package com.example.mediaportal.dto;

public record EpisodeResponse(
        Long id,
        int number,
        String title,
        String audioUrl,
        int durationSeconds
) {
}