package com.example.mediaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "article")
@DiscriminatorValue("ARTICLE")
public class Article extends Content {

    @Column(name = "body", nullable = false, columnDefinition = "text")
    private String body;

    @Column(name = "author", nullable = false)
    private String author;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    protected Article() {
    }

    public Article(String title, String body, String author, Instant publishedAt) {
        super(title);
        this.body = body;
        this.author = author;
        this.publishedAt = publishedAt;
    }

    public void update(String title, String body, String author, Instant publishedAt) {
        setTitle(title);
        this.body = body;
        this.author = author;
        this.publishedAt = publishedAt;
    }

    public String getBody() {
        return body;
    }

    public String getAuthor() {
        return author;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}