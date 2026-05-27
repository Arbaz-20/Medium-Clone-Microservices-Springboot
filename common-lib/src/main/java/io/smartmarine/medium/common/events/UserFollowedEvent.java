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
public class UserFollowedEvent implements Serializable {
    private UUID followerId;
    private UUID followeeId;
    private Instant occurredAt;
}
