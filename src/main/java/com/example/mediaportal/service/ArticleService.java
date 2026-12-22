package com.example.mediaportal.service;

import com.example.mediaportal.dto.ArticleRequest;
import com.example.mediaportal.dto.ArticleResponse;
import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.entity.Article;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.ArticleMapper;
import com.example.mediaportal.repository.ArticleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;
    private final CommentService commentService;

    public ArticleService(ArticleRepository articleRepository, ArticleMapper articleMapper,
                          CommentService commentService) {
        this.articleRepository = articleRepository;
        this.articleMapper = articleMapper;
        this.commentService = commentService;
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = articleRepository.save(articleMapper.toEntity(request));
        return articleMapper.toResponse(article);
    }

    public PageResponse<ArticleResponse> getAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("id"));
        return PageResponse.from(articleRepository.findAll(pageRequest).map(articleMapper::toResponse));
    }

    public ArticleResponse getById(Long id) {
        return articleMapper.toResponse(findArticle(id));
    }

    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = findArticle(id);
        article.update(request.title(), request.body(), request.author(), request.publishedAt());
        // сохраняем сразу, чтобы в ответ попала новая дата изменения
        articleRepository.flush();
        return articleMapper.toResponse(article);
    }

    @Transactional
    public void delete(Long id) {
        articleRepository.delete(findArticle(id));
        // сначала удаляем из PostgreSQL: если не получится, комментарии останутся на месте
        articleRepository.flush();
        commentService.deleteByContentId(id);
    }

    private Article findArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Статья с id=" + id + " не найдена"));
    }
}