package io.smartmarine.medium.comment.dto;

import io.smartmarine.medium.comment.domain.Comment;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
    UUID id,
    UUID articleId,
    UUID parentId,
    UUID authorId,
    String authorUsername,
    String body,
    Instant createdAt,
    Instant updatedAt
) {
    public static CommentResponse from(Comment c) {
        return new CommentResponse(
            c.getId(), c.getArticleId(), c.getParentId(),
            c.getAuthorId(), c.getAuthorUsername(),
            c.isDeleted() ? "[deleted]" : c.getBody(),
            c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}
