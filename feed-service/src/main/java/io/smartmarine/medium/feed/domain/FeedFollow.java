package io.smartmarine.medium.feed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "feed_follows", uniqueConstraints = {
    @UniqueConstraint(name = "uk_feed_follows", columnNames = {"follower_id", "followee_id"})
}, indexes = {
    @Index(name = "idx_feed_follows_follower", columnList = "follower_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedFollow {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "follower_id", nullable = false)
    private UUID followerId;

    @Column(name = "followee_id", nullable = false)
    private UUID followeeId;
}
