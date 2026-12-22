package com.example.mediaportal.controller;

import com.example.mediaportal.AbstractApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VideoApiTest extends AbstractApiTest {

    private static final String PATH = "/api/v1/videos";

    @Test
    void videoCanBeCreatedReadUpdatedAndDeleted() throws Exception {
        String location = create(PATH, video("Первое видео", "https://example.com/1.mp4", 120));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Первое видео"))
                .andExpect(jsonPath("$.durationSeconds").value(120));

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content(video("Новое видео", "https://example.com/2.mp4", 300)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новое видео"));

        mockMvc.perform(get(PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].url").value("https://example.com/2.mp4"));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingVideoReturns404() throws Exception {
        mockMvc.perform(get(PATH + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Видео с id=999999 не найдено"));
    }

    @Test
    void invalidUrlAndDurationReturn400() throws Exception {
        mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON)
                        .content(video("Видео", "не ссылка", -5)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    private String video(String title, String url, int durationSeconds) {
        return """
                {
                  "title": "%s",
                  "url": "%s",
                  "durationSeconds": %d
                }
                """.formatted(title, url, durationSeconds);
    }
}