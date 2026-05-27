package io.smartmarine.medium.article.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "article_views", indexes = {
    @Index(name = "idx_views_article", columnList = "article_id"),
    @Index(name = "idx_views_user", columnList = "user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleView {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "article_id", nullable = false)
    private UUID articleId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "viewed_at", nullable = false, updatable = false)
    private Instant viewedAt;

    @PrePersist
    void onCreate() { viewedAt = Instant.now(); }
}
