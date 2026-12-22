package com.example.mediaportal.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

/**
 * Комментарий к любому контенту. У ответа заполнен parentId, у комментария верхнего уровня он пуст.
 * Поле metadata не имеет фиксированной структуры: его состав может отличаться у каждого документа.
 */
@Document("comments")
public class Comment {

    @Id
    private String id;

    @Indexed
    private final Long contentId;

    private final String parentId;
    private final String author;
    private final String text;
    private final Map<String, Object> metadata;
    private final Instant createdAt;

    public Comment(Long contentId, String parentId, String author, String text,
                   Map<String, Object> metadata, Instant createdAt) {
        this.contentId = contentId;
        this.parentId = parentId;
        this.author = author;
        this.text = text;
        this.metadata = metadata;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public Long getContentId() {
        return contentId;
    }

    public String getParentId() {
        return parentId;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
