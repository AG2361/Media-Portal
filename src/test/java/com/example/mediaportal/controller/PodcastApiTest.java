package com.example.mediaportal.controller;

import com.example.mediaportal.AbstractApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PodcastApiTest extends AbstractApiTest {

    private static final String PATH = "/api/v1/podcasts";
    private static final String AUDIO_URL = "https://example.com/audio.mp3";

    @Test
    void podcastIsSavedWithEpisodesSortedByNumber() throws Exception {
        String location = create(PATH, podcast(
                episode(2, "Коллекции", AUDIO_URL),
                episode(1, "Введение", AUDIO_URL)));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Подкаст о Java"))
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].title").value("Введение"))
                .andExpect(jsonPath("$.episodes[1].title").value("Коллекции"));
    }

    @Test
    void updateReplacesEpisodes() throws Exception {
        String location = create(PATH, podcast(
                episode(1, "Введение", AUDIO_URL),
                episode(2, "Коллекции", AUDIO_URL)));

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(podcast(
                        episode(1, "Новая запись", AUDIO_URL),
                        episode(3, "Потоки", AUDIO_URL))))
                .andExpect(status().isOk());

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].title").value("Новая запись"))
                .andExpect(jsonPath("$.episodes[1].number").value(3));
    }

    @Test
    void deleteRemovesPodcastWithEpisodes() throws Exception {
        String location = create(PATH, podcast(
                episode(1, "Введение", AUDIO_URL),
                episode(2, "Коллекции", AUDIO_URL)));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound());
        assertThat(jdbcTemplate.queryForObject("select count(*) from episode", Long.class)).isZero();
    }

    @Test
    void missingPodcastReturns404() throws Exception {
        mockMvc.perform(get(PATH + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Подкаст с id=999999 не найден"));
    }

    @Test
    void repeatedEpisodeNumbersReturn400() throws Exception {
        mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(podcast(
                        episode(1, "Первый", AUDIO_URL),
                        episode(1, "Тоже первый", AUDIO_URL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Номера эпизодов не должны повторяться"));
    }

    @Test
    void invalidEpisodeReturns400() throws Exception {
        mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(podcast(
                        episode(1, "Введение", "не ссылка"),
                        episode(2, "Коллекции", AUDIO_URL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("episodes[0].audioUrl"));
    }

    private String podcast(String firstEpisode, String secondEpisode) {
        return """
                {
                  "title": "Подкаст о Java",
                  "episodes": [%s, %s]
                }
                """.formatted(firstEpisode, secondEpisode);
    }

    private String episode(int number, String title, String audioUrl) {
        return """
                {
                  "number": %d,
                  "title": "%s",
                  "audioUrl": "%s",
                  "durationSeconds": 600
                }
                """.formatted(number, title, audioUrl);
    }
}
