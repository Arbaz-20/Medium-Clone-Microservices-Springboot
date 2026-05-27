package io.smartmarine.medium.feed.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "feed_articles", indexes = {
    @Index(name = "idx_feed_articles_author", columnList = "author_id"),
    @Index(name = "idx_feed_articles_published", columnList = "published_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedArticle {

    @Id
    @Column(name = "article_id")
    private UUID articleId;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(nullable = false, length = 280)
    private String slug;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String excerpt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feed_article_tags", joinColumns = @JoinColumn(name = "article_id"))
    @Column(name = "tag")
    private List<String> tags;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(nullable = false)
    private double score;

    @Column(nullable = false)
    private boolean deleted;
}
