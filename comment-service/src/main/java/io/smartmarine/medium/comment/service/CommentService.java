package io.smartmarine.medium.comment.service;

import io.smartmarine.medium.comment.domain.Comment;
import io.smartmarine.medium.comment.dto.CommentResponse;
import io.smartmarine.medium.comment.dto.CreateCommentRequest;
import io.smartmarine.medium.comment.messaging.CommentEventPublisher;
import io.smartmarine.medium.comment.repository.CommentRepository;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.events.CommentCreatedEvent;
import io.smartmarine.medium.common.exception.ApiException;
import io.smartmarine.medium.common.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository comments;
    private final CommentEventPublisher events;

    @Transactional
    public CommentResponse create(CreateCommentRequest req, AuthenticatedUser user) {
        UUID parentId = req.parentId();
        UUID articleAuthorId = req.articleAuthorId() != null ? req.articleAuthorId() : user.userId();
        if (parentId != null) {
            Comment parent = comments.findById(parentId)
                .orElseThrow(() -> ApiException.notFound("Parent comment not found"));
            if (!parent.getArticleId().equals(req.articleId())) {
                throw ApiException.badRequest("Parent comment does not belong to this article");
            }
            articleAuthorId = parent.getArticleAuthorId();
        }
        Comment c = comments.save(Comment.builder()
            .articleId(req.articleId())
            .articleAuthorId(articleAuthorId)
            .parentId(parentId)
            .authorId(user.userId())
            .authorUsername(user.username())
            .body(req.body())
            .deleted(false)
            .build());

        events.publishCreated(CommentCreatedEvent.builder()
            .commentId(c.getId())
            .articleId(c.getArticleId())
            .articleAuthorId(articleAuthorId)
            .commenterId(user.userId())
            .snippet(c.getBody().length() > 120 ? c.getBody().substring(0, 120) : c.getBody())
            .occurredAt(Instant.now())
            .build());
        return CommentResponse.from(c);
    }

    public static final Set<String> SORT_FIELDS = Set.of("createdAt", "updatedAt");

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listForArticle(UUID articleId, String q, UUID authorId, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "createdAt");
        return PageResponse.of(
            comments.findTopLevelFiltered(articleId, q, authorId, pageable),
            CommentResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listReplies(UUID parentId, String q, UUID authorId, PageQuery pageQuery) {
        // Replies default to ascending chronological order.
        if (pageQuery.getSortBy() == null && pageQuery.getSortDir() == null) {
            pageQuery.setSortBy("createdAt");
            pageQuery.setSortDir("asc");
        }
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "createdAt");
        return PageResponse.of(
            comments.findRepliesFiltered(parentId, q, authorId, pageable),
            CommentResponse::from);
    }

    @Transactional
    public void delete(UUID commentId, AuthenticatedUser user) {
        Comment c = comments.findById(commentId)
            .orElseThrow(() -> ApiException.notFound("Comment not found"));
        if (!c.getAuthorId().equals(user.userId()) && !user.isAdmin()) {
            throw ApiException.forbidden("Cannot delete this comment");
        }
        c.setDeleted(true);
        comments.save(c);
    }
}
