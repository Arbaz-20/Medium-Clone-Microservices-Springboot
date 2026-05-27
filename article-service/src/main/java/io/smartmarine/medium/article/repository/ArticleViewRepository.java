package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.ArticleView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArticleViewRepository extends JpaRepository<ArticleView, UUID> {
    long countByArticleId(UUID articleId);
}
