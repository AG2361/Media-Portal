package com.example.mediaportal.service;

import com.example.mediaportal.document.Comment;
import com.example.mediaportal.dto.CommentRequest;
import com.example.mediaportal.dto.CommentResponse;
import com.example.mediaportal.exception.InvalidDataException;
import com.example.mediaportal.exception.NotFoundException;
import com.example.mediaportal.mapper.CommentMapper;
import com.example.mediaportal.repository.CommentRepository;
import com.example.mediaportal.repository.ContentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ContentRepository contentRepository;

    private CommentService commentService;

    @BeforeEach
    void setUp() {
        commentService = new CommentService(commentRepository, contentRepository, new CommentMapper());
    }

    @Test
    void createSavesTopLevelComment() {
        when(contentRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.save(any(Comment.class))).thenAnswer(call -> call.getArgument(0));

        CommentResponse response = commentService.create(1L, request(Map.of("rating", 5)));

        assertThat(response.parentId()).isNull();
        assertThat(response.text()).isEqualTo("Текст");
        assertThat(response.metadata()).containsEntry("rating", 5);
        assertThat(response.replies()).isEmpty();
    }

    @Test
    void createThrowsWhenContentIsMissing() {
        when(contentRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> commentService.create(999L, request(null)))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Контент с id=999 не найден");
        verifyNoInteractions(commentRepository);
    }

    @Test
    void createRejectsForbiddenMetadataKeysAtAnyLevel() {
        when(contentRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> commentService.create(1L, request(Map.of("a.b", 1))))
                .isInstanceOf(InvalidDataException.class);
        assertThatThrownBy(() -> commentService.create(1L, request(Map.of("list", List.of(Map.of("$set", 1))))))
                .isInstanceOf(InvalidDataException.class);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void replyKeepsParentId() {
        when(contentRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.existsByIdAndContentId("parent", 1L)).thenReturn(true);
        when(commentRepository.save(any(Comment.class))).thenAnswer(call -> call.getArgument(0));

        CommentResponse response = commentService.reply(1L, "parent", request(null));

        assertThat(response.parentId()).isEqualTo("parent");
        assertThat(response.metadata()).isEmpty();
    }

    @Test
    void replyThrowsWhenParentIsMissing() {
        when(contentRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.existsByIdAndContentId("unknown", 1L)).thenReturn(false);

        assertThatThrownBy(() -> commentService.reply(1L, "unknown", request(null)))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Комментарий с id=unknown не найден");
    }

    @Test
    void getTreeNestsReplies() {
        when(contentRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.findByContentIdOrderByCreatedAtAscIdAsc(1L)).thenReturn(List.of(
                comment("1", null), comment("2", "1"), comment("3", "2"), comment("4", null)));

        List<CommentResponse> tree = commentService.getTree(1L);

        assertThat(tree).hasSize(2);
        assertThat(tree.get(0).id()).isEqualTo("1");
        assertThat(tree.get(0).replies().get(0).id()).isEqualTo("2");
        assertThat(tree.get(0).replies().get(0).replies().get(0).id()).isEqualTo("3");
        assertThat(tree.get(1).id()).isEqualTo("4");
        assertThat(tree.get(1).replies()).isEmpty();
    }

    @Test
    void deleteByContentIdRemovesComments() {
        commentService.deleteByContentId(1L);

        verify(commentRepository).deleteByContentId(1L);
    }

    private CommentRequest request(Map<String, Object> metadata) {
        return new CommentRequest("Автор", "Текст", metadata);
    }

    private Comment comment(String id, String parentId) {
        Comment comment = new Comment(1L, parentId, "Автор", "Текст", Map.of(), Instant.now());
        ReflectionTestUtils.setField(comment, "id", id);
        return comment;
    }
}
