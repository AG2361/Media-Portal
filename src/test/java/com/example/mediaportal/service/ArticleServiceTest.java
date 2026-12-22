package com.example.mediaportal.service;

import com.example.mediaportal.dto.ArticleRequest;
import com.example.mediaportal.dto.ArticleResponse;
import com.example.mediaportal.dto.PageResponse;
import com.example.mediaportal.entity.Article;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.ArticleMapper;
import com.example.mediaportal.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final Instant PUBLISHED_AT = Instant.parse("2026-12-22T10:00:00Z");

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CommentService commentService;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository, new ArticleMapper(), commentService);
    }

    @Test
    void createSavesArticle() {
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        ArticleResponse response = articleService.create(request("Заголовок"));

        assertThat(response.title()).isEqualTo("Заголовок");
        assertThat(response.body()).isEqualTo("Текст");
        assertThat(response.author()).isEqualTo("Автор");
        assertThat(response.publishedAt()).isEqualTo(PUBLISHED_AT);
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void getAllReturnsPage() {
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        when(articleRepository.findAll(pageRequest))
                .thenReturn(new PageImpl<>(List.of(article()), pageRequest, 1));

        PageResponse<ArticleResponse> response = articleService.getAll(0, 20);

        assertThat(response.items()).hasSize(1);
        assertThat(response.totalElements()).isEqualTo(1);
    }

    @Test
    void getByIdReturnsArticle() {
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article()));

        assertThat(articleService.getById(1L).title()).isEqualTo("Старый заголовок");
    }

    @Test
    void getByIdThrowsWhenArticleIsMissing() {
        when(articleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Статья с id=999 не найдена");
    }

    @Test
    void updateChangesArticle() {
        Article article = article();
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));

        ArticleResponse response = articleService.update(1L, request("Новый заголовок"));

        assertThat(response.title()).isEqualTo("Новый заголовок");
        assertThat(article.getBody()).isEqualTo("Текст");
        verify(articleRepository).flush();
    }

    @Test
    void updateThrowsWhenArticleIsMissing() {
        when(articleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.update(999L, request("Заголовок")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesArticle() {
        Article article = article();
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));

        articleService.delete(1L);

        verify(articleRepository).delete(article);
        verify(commentService).deleteByContentId(1L);
    }

    @Test
    void deleteThrowsWhenArticleIsMissing() {
        when(articleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.delete(999L))
                .isInstanceOf(NotFoundException.class);
        verify(articleRepository, never()).delete(any(Article.class));
    }

    private ArticleRequest request(String title) {
        return new ArticleRequest(title, "Текст", "Автор", PUBLISHED_AT);
    }

    private Article article() {
        return new Article("Старый заголовок", "Старый текст", "Автор", PUBLISHED_AT);
    }
}