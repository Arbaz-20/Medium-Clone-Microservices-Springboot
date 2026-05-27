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
public class CommentCreatedEvent implements Serializable {
    private UUID commentId;
    private UUID articleId;
    private UUID articleAuthorId;
    private UUID commenterId;
    private String snippet;
    private Instant occurredAt;
}
