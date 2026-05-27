package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Article;
import io.smartmarine.medium.article.domain.ArticleStatus;
import io.smartmarine.medium.article.domain.Tag;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Composable JPA Specifications for the Article entity.
 * Each helper returns a Specification that contributes one predicate; combine with {@code .and(...)}.
 * Null/blank arguments short-circuit to a no-op so callers can pass optional query parameters directly.
 */
public final class ArticleSpecifications {

    private ArticleSpecifications() {}

    public static Specification<Article> status(ArticleStatus status) {
        return (root, q, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Article> authorId(UUID authorId) {
        return (root, q, cb) -> authorId == null ? cb.conjunction() : cb.equal(root.get("authorId"), authorId);
    }

    public static Specification<Article> authorUsername(String username) {
        return (root, q, cb) -> (username == null || username.isBlank())
            ? cb.conjunction()
            : cb.equal(cb.lower(root.get("authorUsername")), username.toLowerCase());
    }

    public static Specification<Article> hasTag(String tagSlug) {
        return (root, q, cb) -> {
            if (tagSlug == null || tagSlug.isBlank()) return cb.conjunction();
            q.distinct(true);
            Join<Article, Tag> tags = root.join("tags", JoinType.INNER);
            return cb.equal(tags.get("slug"), tagSlug);
        };
    }

    public static Specification<Article> textSearch(String text) {
        return (root, q, cb) -> {
            if (text == null || text.isBlank()) return cb.conjunction();
            String pattern = "%" + text.trim().toLowerCase() + "%";
            return cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("excerpt")), pattern)
            );
        };
    }

    public static Specification<Article> publishedBetween(Instant from, Instant to) {
        return (root, q, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (from != null) ps.add(cb.greaterThanOrEqualTo(root.get("publishedAt"), from));
            if (to != null) ps.add(cb.lessThanOrEqualTo(root.get("publishedAt"), to));
            return ps.isEmpty() ? cb.conjunction() : cb.and(ps.toArray(new Predicate[0]));
        };
    }

    public static Specification<Article> notRemoved() {
        return (root, q, cb) -> cb.notEqual(root.get("status"), ArticleStatus.REMOVED);
    }

    public static Specification<Article> minClapCount(Long min) {
        return (root, q, cb) -> min == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("clapCount"), min);
    }
}
