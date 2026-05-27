package io.smartmarine.medium.feed.repository;

import io.smartmarine.medium.feed.domain.FeedArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FeedArticleRepository extends JpaRepository<FeedArticle, UUID> {

    /**
     * Follow-feed query. Sorting comes from {@code Pageable} so callers can sort by
     * publishedAt / score / title.
     */
    @Query("""
        select a from FeedArticle a
        where a.deleted = false and a.authorId in :authorIds
          and (:tag is null or :tag = ''
               or exists (select 1 from FeedArticle fa2 join fa2.tags t2
                          where fa2 = a and t2 = :tag))
          and (:q is null or :q = ''
               or lower(a.title) like lower(concat('%', :q, '%'))
               or lower(coalesce(a.excerpt, '')) like lower(concat('%', :q, '%')))
          and (:dateFrom is null or a.publishedAt >= :dateFrom)
          and (:dateTo is null or a.publishedAt <= :dateTo)
        """)
    Page<FeedArticle> findFollowingFeed(@Param("authorIds") List<UUID> authorIds,
                                        @Param("tag") String tag,
                                        @Param("q") String q,
                                        @Param("dateFrom") Instant dateFrom,
                                        @Param("dateTo") Instant dateTo,
                                        Pageable pageable);

    @Query("""
        select distinct a from FeedArticle a join a.tags t
        where a.deleted = false and t = :tag
          and (:q is null or :q = ''
               or lower(a.title) like lower(concat('%', :q, '%'))
               or lower(coalesce(a.excerpt, '')) like lower(concat('%', :q, '%')))
          and (:dateFrom is null or a.publishedAt >= :dateFrom)
          and (:dateTo is null or a.publishedAt <= :dateTo)
        """)
    Page<FeedArticle> findByTagFiltered(@Param("tag") String tag,
                                        @Param("q") String q,
                                        @Param("dateFrom") Instant dateFrom,
                                        @Param("dateTo") Instant dateTo,
                                        Pageable pageable);

    @Query("""
        select distinct a from FeedArticle a join a.tags t
        where a.deleted = false and t in :tags
          and (:q is null or :q = ''
               or lower(a.title) like lower(concat('%', :q, '%'))
               or lower(coalesce(a.excerpt, '')) like lower(concat('%', :q, '%')))
          and (:dateFrom is null or a.publishedAt >= :dateFrom)
          and (:dateTo is null or a.publishedAt <= :dateTo)
        """)
    Page<FeedArticle> findByTagsScored(@Param("tags") List<String> tags,
                                       @Param("q") String q,
                                       @Param("dateFrom") Instant dateFrom,
                                       @Param("dateTo") Instant dateTo,
                                       Pageable pageable);
}
