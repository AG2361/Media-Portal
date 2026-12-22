package com.example.mediaportal.repository;

import com.example.mediaportal.document.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByContentIdOrderByCreatedAtAscIdAsc(Long contentId);

    boolean existsByIdAndContentId(String id, Long contentId);

    void deleteByContentId(Long contentId);
}
