package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TagRepository extends JpaRepository<Tag, UUID> {
    Optional<Tag> findBySlug(String slug);
    Page<Tag> findAllByOrderByUseCountDesc(Pageable pageable);
    Page<Tag> findByNameContainingIgnoreCase(String q, Pageable pageable);
}
