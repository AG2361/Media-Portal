package com.example.mediaportal.controller;

import com.example.mediaportal.dto.CommentRequest;
import com.example.mediaportal.dto.CommentResponse;
import com.example.mediaportal.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content/{contentId}/comments")
@Tag(name = "Комментарии")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить комментарий к статье, видео или подкасту")
    public CommentResponse create(@PathVariable Long contentId, @Valid @RequestBody CommentRequest request) {
        return commentService.create(contentId, request);
    }

    @PostMapping("/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ответить на комментарий")
    public CommentResponse reply(@PathVariable Long contentId, @PathVariable String commentId,
                                 @Valid @RequestBody CommentRequest request) {
        return commentService.reply(contentId, commentId, request);
    }

    @GetMapping
    @Operation(summary = "Получить дерево комментариев")
    public List<CommentResponse> getTree(@PathVariable Long contentId) {
        return commentService.getTree(contentId);
    }
}
