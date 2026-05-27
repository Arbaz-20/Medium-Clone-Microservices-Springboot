package io.smartmarine.medium.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticlePublishedEvent implements Serializable {
    private UUID articleId;
    private UUID authorId;
    private String slug;
    private String title;
    private String excerpt;
    private List<String> tags;
    private Instant publishedAt;
}
