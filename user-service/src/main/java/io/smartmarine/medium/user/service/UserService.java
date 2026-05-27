package io.smartmarine.medium.user.service;

import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.events.UserFollowedEvent;
import io.smartmarine.medium.common.exception.ApiException;
import io.smartmarine.medium.common.security.AuthenticatedUser;
import io.smartmarine.medium.user.domain.Follow;
import io.smartmarine.medium.user.domain.Profile;
import io.smartmarine.medium.user.dto.ProfileResponse;
import io.smartmarine.medium.user.dto.UpdateProfileRequest;
import io.smartmarine.medium.user.messaging.UserEventPublisher;
import io.smartmarine.medium.user.repository.FollowRepository;
import io.smartmarine.medium.user.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProfileRepository profiles;
    private final FollowRepository follows;
    private final UserEventPublisher publisher;

    @Transactional(readOnly = true)
    public ProfileResponse getByUsername(String username, AuthenticatedUser viewer) {
        Profile p = profiles.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> ApiException.notFound("User not found"));
        boolean followed = viewer != null
            && follows.existsByFollowerIdAndFolloweeId(viewer.userId(), p.getUserId());
        return toResponse(p, followed);
    }

    @Transactional
    public ProfileResponse updateMyProfile(UUID userId, UpdateProfileRequest req) {
        Profile p = profiles.findById(userId)
            .orElseThrow(() -> ApiException.notFound("Profile not found"));
        if (req.displayName() != null) p.setDisplayName(req.displayName());
        if (req.bio() != null) p.setBio(req.bio());
        if (req.avatarUrl() != null) p.setAvatarUrl(req.avatarUrl());
        if (req.coverUrl() != null) p.setCoverUrl(req.coverUrl());
        if (req.location() != null) p.setLocation(req.location());
        if (req.websiteUrl() != null) p.setWebsiteUrl(req.websiteUrl());
        return toResponse(profiles.save(p), false);
    }

    @Transactional
    public void follow(UUID followerId, String username) {
        Profile target = profiles.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> ApiException.notFound("User not found"));
        if (target.getUserId().equals(followerId)) {
            throw ApiException.badRequest("Cannot follow yourself");
        }
        if (follows.existsByFollowerIdAndFolloweeId(followerId, target.getUserId())) {
            return;
        }
        follows.save(Follow.builder()
            .followerId(followerId)
            .followeeId(target.getUserId())
            .build());
        target.setFollowerCount(target.getFollowerCount() + 1);
        profiles.findById(followerId).ifPresent(f -> {
            f.setFollowingCount(f.getFollowingCount() + 1);
            profiles.save(f);
        });
        profiles.save(target);
        publisher.publishFollowed(UserFollowedEvent.builder()
            .followerId(followerId)
            .followeeId(target.getUserId())
            .occurredAt(Instant.now())
            .build());
    }

    @Transactional
    public void unfollow(UUID followerId, String username) {
        Profile target = profiles.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> ApiException.notFound("User not found"));
        if (!follows.existsByFollowerIdAndFolloweeId(followerId, target.getUserId())) return;
        follows.deleteByFollowerIdAndFolloweeId(followerId, target.getUserId());
        target.setFollowerCount(Math.max(0, target.getFollowerCount() - 1));
        profiles.findById(followerId).ifPresent(f -> {
            f.setFollowingCount(Math.max(0, f.getFollowingCount() - 1));
            profiles.save(f);
        });
        profiles.save(target);
    }

    public static final Set<String> FOLLOW_SORT_FIELDS = Set.of("createdAt");

    @Transactional(readOnly = true)
    public PageResponse<ProfileResponse> followers(String username, String q, PageQuery pageQuery) {
        Profile target = profiles.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> ApiException.notFound("User not found"));
        Pageable pageable = pageQuery.toPageableStrict(FOLLOW_SORT_FIELDS, "createdAt");
        Page<Follow> result = follows.findFollowersFiltered(target.getUserId(), q, pageable);
        return PageResponse.of(result, f -> profiles.findById(f.getFollowerId())
            .map(p -> toResponse(p, false))
            .orElse(null));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProfileResponse> following(String username, String q, PageQuery pageQuery) {
        Profile target = profiles.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> ApiException.notFound("User not found"));
        Pageable pageable = pageQuery.toPageableStrict(FOLLOW_SORT_FIELDS, "createdAt");
        Page<Follow> result = follows.findFollowingFiltered(target.getUserId(), q, pageable);
        return PageResponse.of(result, f -> profiles.findById(f.getFolloweeId())
            .map(p -> toResponse(p, false))
            .orElse(null));
    }

    @Transactional(readOnly = true)
    public List<UUID> followingIds(UUID followerId) {
        return follows.findByFollowerId(followerId).stream().map(Follow::getFolloweeId).toList();
    }

    private ProfileResponse toResponse(Profile p, boolean followed) {
        return new ProfileResponse(
            p.getUserId(), p.getUsername(), p.getDisplayName(), p.getBio(),
            p.getAvatarUrl(), p.getCoverUrl(), p.getLocation(), p.getWebsiteUrl(),
            p.getFollowerCount(), p.getFollowingCount(), followed
        );
    }
}
