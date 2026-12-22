package com.example.mediaportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CommentRequest(
        @NotBlank(message = "Автор обязателен")
        @Size(max = 255, message = "Имя автора не длиннее 255 символов")
        String author,

        @NotBlank(message = "Текст комментария обязателен")
        @Size(max = 5000, message = "Текст комментария не длиннее 5000 символов")
        String text,

        @Schema(description = "Необязательные данные с произвольным набором полей",
                example = "{\"rating\": 5, \"tags\": [\"java\", \"spring\"]}")
        Map<String, Object> metadata
) {
}
