package com.example.mediaportal.service;

import com.example.mediaportal.document.Comment;
import com.example.mediaportal.dto.CommentRequest;
import com.example.mediaportal.dto.CommentResponse;
import com.example.mediaportal.exception.InvalidDataException;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.CommentMapper;
import com.example.mediaportal.repository.CommentRepository;
import com.example.mediaportal.repository.ContentRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private static final String TOP_LEVEL = "";

    private final CommentRepository commentRepository;
    private final ContentRepository contentRepository;
    private final CommentMapper commentMapper;

    public CommentService(CommentRepository commentRepository, ContentRepository contentRepository,
                          CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.contentRepository = contentRepository;
        this.commentMapper = commentMapper;
    }

    public CommentResponse create(Long contentId, CommentRequest request) {
        checkContentExists(contentId);
        return save(contentId, null, request);
    }

    public CommentResponse reply(Long contentId, String parentId, CommentRequest request) {
        checkContentExists(contentId);
        if (!commentRepository.existsByIdAndContentId(parentId, contentId)) {
            throw new NotFoundException("Комментарий с id=" + parentId + " не найден");
        }
        return save(contentId, parentId, request);
    }

    public List<CommentResponse> getTree(Long contentId) {
        checkContentExists(contentId);
        Map<String, List<Comment>> commentsByParent = commentRepository
                .findByContentIdOrderByCreatedAtAscIdAsc(contentId).stream()
                .collect(Collectors.groupingBy(
                        comment -> Objects.requireNonNullElse(comment.getParentId(), TOP_LEVEL)));
        return buildReplies(TOP_LEVEL, commentsByParent);
    }

    public void deleteByContentId(Long contentId) {
        commentRepository.deleteByContentId(contentId);
    }

    private CommentResponse save(Long contentId, String parentId, CommentRequest request) {
        checkMetadataKeys(request.metadata());
        Comment comment = commentRepository.save(commentMapper.toDocument(contentId, parentId, request));
        return commentMapper.toResponse(comment, List.of());
    }

    private List<CommentResponse> buildReplies(String parentId, Map<String, List<Comment>> commentsByParent) {
        return commentsByParent.getOrDefault(parentId, List.of()).stream()
                .map(comment -> commentMapper.toResponse(comment, buildReplies(comment.getId(), commentsByParent)))
                .toList();
    }

    private void checkContentExists(Long contentId) {
        if (!contentRepository.existsById(contentId)) {
            throw new NotFoundException("Контент с id=" + contentId + " не найден");
        }
    }

    // такие имена полей имеют в MongoDB и Spring Data особое значение
    private void checkMetadataKeys(Object value) {
        if (value instanceof Map<?, ?> map) {
            map.forEach((key, nested) -> {
                String name = String.valueOf(key);
                if (name.isBlank() || name.contains(".") || name.startsWith("$") || name.startsWith("_")) {
                    throw new InvalidDataException("Недопустимое имя поля в metadata: '" + name + "'");
                }
                checkMetadataKeys(nested);
            });
        } else if (value instanceof Collection<?> items) {
            items.forEach(this::checkMetadataKeys);
        }
    }
}
