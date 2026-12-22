package com.example.mediaportal.mapper;

import com.example.mediaportal.document.Comment;
import com.example.mediaportal.dto.CommentRequest;
import com.example.mediaportal.dto.CommentResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Component
public class CommentMapper {

    public Comment toDocument(Long contentId, String parentId, CommentRequest request) {
        return new Comment(
                contentId,
                parentId,
                request.author(),
                request.text(),
                request.metadata() == null ? Map.of() : request.metadata(),
                // MongoDB хранит время с точностью до миллисекунд
                Instant.now().truncatedTo(ChronoUnit.MILLIS)
        );
    }

    public CommentResponse toResponse(Comment comment, List<CommentResponse> replies) {
        return new CommentResponse(
                comment.getId(),
                comment.getParentId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getMetadata(),
                comment.getCreatedAt(),
                replies
        );
    }
}
