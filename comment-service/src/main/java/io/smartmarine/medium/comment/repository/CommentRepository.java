package io.smartmarine.medium.comment.repository;

import io.smartmarine.medium.comment.domain.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {
    Page<Comment> findByArticleIdAndParentIdIsNullAndDeletedFalse(UUID articleId, Pageable pageable);
    Page<Comment> findByParentIdAndDeletedFalse(UUID parentId, Pageable pageable);

    @Query("""
        select c from Comment c
        where c.articleId = :articleId and c.parentId is null and c.deleted = false
          and (:q is null or :q = '' or lower(c.body) like lower(concat('%', :q, '%')))
          and (:authorId is null or c.authorId = :authorId)
        """)
    Page<Comment> findTopLevelFiltered(@Param("articleId") UUID articleId,
                                       @Param("q") String q,
                                       @Param("authorId") UUID authorId,
                                       Pageable pageable);

    @Query("""
        select c from Comment c
        where c.parentId = :parentId and c.deleted = false
          and (:q is null or :q = '' or lower(c.body) like lower(concat('%', :q, '%')))
          and (:authorId is null or c.authorId = :authorId)
        """)
    Page<Comment> findRepliesFiltered(@Param("parentId") UUID parentId,
                                      @Param("q") String q,
                                      @Param("authorId") UUID authorId,
                                      Pageable pageable);
}
