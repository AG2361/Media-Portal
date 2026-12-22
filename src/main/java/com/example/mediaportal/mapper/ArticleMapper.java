package com.example.mediaportal.mapper;

import com.example.mediaportal.dto.ArticleRequest;
import com.example.mediaportal.dto.ArticleResponse;
import com.example.mediaportal.entity.Article;
import org.springframework.stereotype.Component;

@Component
public class ArticleMapper {

    public Article toEntity(ArticleRequest request) {
        return new Article(request.title(), request.body(), request.author(), request.publishedAt());
    }

    public ArticleResponse toResponse(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getBody(),
                article.getAuthor(),
                article.getPublishedAt(),
                article.getCreatedAt(),
                article.getUpdatedAt()
        );
    }
}