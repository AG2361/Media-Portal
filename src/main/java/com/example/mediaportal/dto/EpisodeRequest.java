package com.example.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record EpisodeRequest(
        @NotNull(message = "Номер эпизода обязателен")
        @Positive(message = "Номер эпизода должен быть больше нуля")
        Integer number,

        @NotBlank(message = "Заголовок эпизода обязателен")
        @Size(max = 255, message = "Заголовок эпизода не длиннее 255 символов")
        String title,

        @NotBlank(message = "URL аудиофайла обязателен")
        @Size(max = 2048, message = "URL аудиофайла не длиннее 2048 символов")
        @URL(regexp = "^https?://.+", message = "Укажите корректный URL, начиная с http:// или https://")
        String audioUrl,

        @NotNull(message = "Длительность обязательна")
        @Positive(message = "Длительность должна быть больше нуля")
        Integer durationSeconds
) {
}