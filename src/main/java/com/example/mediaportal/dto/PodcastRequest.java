package com.example.mediaportal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PodcastRequest(
        @NotBlank(message = "Заголовок обязателен")
        @Size(max = 255, message = "Заголовок не длиннее 255 символов")
        String title,

        @NotNull(message = "Список эпизодов обязателен")
        List<@Valid @NotNull(message = "Эпизод не может быть пустым") EpisodeRequest> episodes
) {
}