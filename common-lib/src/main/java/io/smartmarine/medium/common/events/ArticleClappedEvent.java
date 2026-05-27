package io.smartmarine.medium.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleClappedEvent implements Serializable {
    private UUID articleId;
    private UUID authorId;
    private UUID clapperId;
    private int clapCount;
    private Instant occurredAt;
}
