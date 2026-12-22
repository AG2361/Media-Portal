package com.example.mediaportal.controller;

import com.example.mediaportal.AbstractApiTest;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommentApiTest extends AbstractApiTest {

    @Test
    void repliesOfAnyLevelAreReturnedAsTree() throws Exception {
        String comments = commentsPath(createArticle());
        String first = addComment(comments, "Первый");
        String reply = addComment(comments + "/" + first + "/replies", "Ответ");
        addComment(comments + "/" + reply + "/replies", "Ответ на ответ");
        addComment(comments, "Второй");

        mockMvc.perform(get(comments))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].text").value("Первый"))
                .andExpect(jsonPath("$[0].replies[0].text").value("Ответ"))
                .andExpect(jsonPath("$[0].replies[0].parentId").value(first))
                .andExpect(jsonPath("$[0].replies[0].replies[0].text").value("Ответ на ответ"))
                .andExpect(jsonPath("$[1].text").value("Второй"))
                .andExpect(jsonPath("$[1].replies.length()").value(0));
    }

    @Test
    void commentsKeepMetadataOfDifferentShape() throws Exception {
        String comments = commentsPath(createArticle());
        addComment(comments, "С оценкой", """
                {"rating": 5, "tags": ["java", "spring"]}""");
        addComment(comments, "С устройством", """
                {"device": {"os": "Windows", "mobile": false}}""");

        mockMvc.perform(get(comments))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].metadata.rating").value(5))
                .andExpect(jsonPath("$[0].metadata.tags[1]").value("spring"))
                .andExpect(jsonPath("$[1].metadata.device.os").value("Windows"))
                .andExpect(jsonPath("$[1].metadata.device.mobile").value(false));
    }

    @Test
    void commentsWorkForAnyContentAndAreDeletedWithIt() throws Exception {
        for (String location : new String[]{createArticle(), createVideo(), createPodcast()}) {
            addComment(commentsPath(location), "Комментарий");
            assertThat(commentRepository.count()).isEqualTo(1);

            mockMvc.perform(delete(location))
                    .andExpect(status().isNoContent());

            assertThat(commentRepository.count()).isZero();
        }
    }

    @Test
    void missingContentReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/content/999999/comments"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Контент с id=999999 не найден"));

        mockMvc.perform(post("/api/v1/content/999999/comments")
                        .contentType(MediaType.APPLICATION_JSON).content(comment("Текст", "{}")))
                .andExpect(status().isNotFound());
    }

    @Test
    void replyToMissingOrForeignCommentReturns404() throws Exception {
        String comments = commentsPath(createArticle());
        String foreign = addComment(commentsPath(createVideo()), "Комментарий к видео");

        for (String parentId : new String[]{"unknown", foreign}) {
            mockMvc.perform(post(comments + "/" + parentId + "/replies")
                            .contentType(MediaType.APPLICATION_JSON).content(comment("Ответ", "{}")))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void invalidCommentReturns400() throws Exception {
        String comments = commentsPath(createArticle());

        mockMvc.perform(post(comments).contentType(MediaType.APPLICATION_JSON).content(comment("", "{}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("text"));

        mockMvc.perform(post(comments).contentType(MediaType.APPLICATION_JSON)
                        .content(comment("Текст", "{\"a.b\": 1}")))
                .andExpect(status().isBadRequest());
    }

    private String createArticle() throws Exception {
        return create("/api/v1/articles", """
                {"title": "Статья", "body": "Текст", "author": "Александр", "publishedAt": "2026-12-22T10:00:00Z"}
                """);
    }

    private String createVideo() throws Exception {
        return create("/api/v1/videos", """
                {"title": "Видео", "url": "https://example.com/1.mp4", "durationSeconds": 120}
                """);
    }

    private String createPodcast() throws Exception {
        return create("/api/v1/podcasts", """
                {"title": "Подкаст", "episodes": []}
                """);
    }

    private String commentsPath(String contentLocation) {
        String contentId = contentLocation.substring(contentLocation.lastIndexOf('/') + 1);
        return "/api/v1/content/" + contentId + "/comments";
    }

    private String addComment(String path, String text) throws Exception {
        return addComment(path, text, "{}");
    }

    private String addComment(String path, String text, String metadata) throws Exception {
        String response = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON).content(comment(text, metadata)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private String comment(String text, String metadata) {
        return """
                {"author": "Александр", "text": "%s", "metadata": %s}
                """.formatted(text, metadata);
    }
}
