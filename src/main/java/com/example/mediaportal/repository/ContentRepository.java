package com.example.mediaportal.repository;

import com.example.mediaportal.entity.Content;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentRepository extends JpaRepository<Content, Long> {
}
