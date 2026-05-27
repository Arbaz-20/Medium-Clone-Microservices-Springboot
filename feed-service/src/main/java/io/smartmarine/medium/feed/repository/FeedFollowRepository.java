package io.smartmarine.medium.feed.repository;

import io.smartmarine.medium.feed.domain.FeedFollow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FeedFollowRepository extends JpaRepository<FeedFollow, UUID> {
    boolean existsByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);
    List<FeedFollow> findByFollowerId(UUID followerId);
}
