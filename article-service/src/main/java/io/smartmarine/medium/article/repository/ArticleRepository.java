package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Article;
import io.smartmarine.medium.article.domain.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArticleRepository extends JpaRepository<Article, UUID>, JpaSpecificationExecutor<Article> {
    Optional<Article> findBySlug(String slug);
    boolean existsBySlug(String slug);

    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);
    Page<Article> findByStatusAndAuthorId(ArticleStatus status, UUID authorId, Pageable pageable);
    Page<Article> findByAuthorId(UUID authorId, Pageable pageable);

    @Query("""
        select a from Article a
        where a.status = io.smartmarine.medium.article.domain.ArticleStatus.PUBLISHED
        and (lower(a.title) like lower(concat('%', :q, '%'))
             or lower(a.excerpt) like lower(concat('%', :q, '%')))
        """)
    Page<Article> searchPublished(@Param("q") String query, Pageable pageable);

    @Query("""
        select a from Article a join a.tags t
        where a.status = io.smartmarine.medium.article.domain.ArticleStatus.PUBLISHED
        and t.slug = :tagSlug
        """)
    Page<Article> findPublishedByTag(@Param("tagSlug") String tagSlug, Pageable pageable);

    @Query("""
        select a from Article a
        where a.status = io.smartmarine.medium.article.domain.ArticleStatus.PUBLISHED
        and a.authorId in :authorIds
        order by a.publishedAt desc
        """)
    Page<Article> findPublishedByAuthors(@Param("authorIds") List<UUID> authorIds, Pageable pageable);

    @Query("select a from Article a where a.status = io.smartmarine.medium.article.domain.ArticleStatus.PUBLISHED and a.publishedAt >= :since")
    List<Article> findRecentPublished(@Param("since") Instant since);
}
