package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BookmarkRepository extends JpaRepository<Bookmark, UUID> {
    Optional<Bookmark> findByUserIdAndArticleId(UUID userId, UUID articleId);
    void deleteByUserIdAndArticleId(UUID userId, UUID articleId);
    Page<Bookmark> findByUserId(UUID userId, Pageable pageable);
}
