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

class ArticleApiTest extends AbstractApiTest {

    private static final String PATH = "/api/v1/articles";

    @Test
    void articleCanBeCreatedReadUpdatedAndDeleted() throws Exception {
        String location = create(PATH, article("Первая статья"));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Первая статья"))
                .andExpect(jsonPath("$.author").value("Александр"));

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(article("Новый заголовок")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новый заголовок"));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новый заголовок"));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void listIsReturnedByPages() throws Exception {
        create(PATH, article("Первая"));
        create(PATH, article("Вторая"));
        create(PATH, article("Третья"));

        mockMvc.perform(get(PATH).param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Третья"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void missingArticleReturns404() throws Exception {
        mockMvc.perform(get(PATH + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Статья с id=999999 не найдена"));

        mockMvc.perform(put(PATH + "/999999").contentType(MediaType.APPLICATION_JSON).content(article("Статья")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(PATH + "/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void emptyTitleReturns400() throws Exception {
        mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(article("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("Заголовок обязателен"));
    }

    @Test
    void brokenJsonReturns400() throws Exception {
        mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content("{ это не json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidParametersReturn400() throws Exception {
        mockMvc.perform(get(PATH).param("size", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(PATH + "/abc"))
                .andExpect(status().isBadRequest());
    }

    private String article(String title) {
        return """
                {
                  "title": "%s",
                  "body": "Текст статьи",
                  "author": "Александр",
                  "publishedAt": "2026-12-22T10:00:00Z"
                }
                """.formatted(title);
    }
}
