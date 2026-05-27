package io.smartmarine.medium.feed.dto;

import io.smartmarine.medium.feed.domain.FeedArticle;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FeedArticleResponse(
    UUID articleId,
    UUID authorId,
    String slug,
    String title,
    String excerpt,
    List<String> tags,
    Instant publishedAt,
    double score
) {
    public static FeedArticleResponse from(FeedArticle a) {
        return new FeedArticleResponse(
            a.getArticleId(), a.getAuthorId(), a.getSlug(), a.getTitle(),
            a.getExcerpt(), a.getTags(), a.getPublishedAt(), a.getScore()
        );
    }
}
