package com.example.mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ArticleRequest(
        @NotBlank(message = "Заголовок обязателен")
        @Size(max = 255, message = "Заголовок не длиннее 255 символов")
        String title,

        @NotBlank(message = "Текст обязателен")
        String body,

        @NotBlank(message = "Автор обязателен")
        @Size(max = 255, message = "Имя автора не длиннее 255 символов")
        String author,

        @NotNull(message = "Дата публикации обязательна")
        Instant publishedAt
) {
}