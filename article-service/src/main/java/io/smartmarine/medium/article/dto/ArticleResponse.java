package io.smartmarine.medium.article.dto;

import io.smartmarine.medium.article.domain.Article;
import io.smartmarine.medium.article.domain.Tag;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record ArticleResponse(
    UUID id,
    String slug,
    String title,
    String excerpt,
    String content,
    String coverImageUrl,
    UUID authorId,
    String authorUsername,
    String status,
    int readingTimeMinutes,
    long clapCount,
    long viewCount,
    long commentCount,
    List<String> tags,
    Instant publishedAt,
    Instant createdAt,
    Instant updatedAt
) {
    public static ArticleResponse from(Article a) {
        return new ArticleResponse(
            a.getId(), a.getSlug(), a.getTitle(), a.getExcerpt(), a.getContent(),
            a.getCoverImageUrl(), a.getAuthorId(), a.getAuthorUsername(),
            a.getStatus().name(), a.getReadingTimeMinutes(), a.getClapCount(),
            a.getViewCount(), a.getCommentCount(),
            a.getTags().stream().map(Tag::getSlug).collect(Collectors.toList()),
            a.getPublishedAt(), a.getCreatedAt(), a.getUpdatedAt()
        );
    }

    public static ArticleResponse summary(Article a) {
        return new ArticleResponse(
            a.getId(), a.getSlug(), a.getTitle(), a.getExcerpt(), null,
            a.getCoverImageUrl(), a.getAuthorId(), a.getAuthorUsername(),
            a.getStatus().name(), a.getReadingTimeMinutes(), a.getClapCount(),
            a.getViewCount(), a.getCommentCount(),
            a.getTags().stream().map(Tag::getSlug).collect(Collectors.toList()),
            a.getPublishedAt(), a.getCreatedAt(), a.getUpdatedAt()
        );
    }
}
