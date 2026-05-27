package io.smartmarine.medium.user.dto;

import java.util.UUID;

public record ProfileResponse(
    UUID userId,
    String username,
    String displayName,
    String bio,
    String avatarUrl,
    String coverUrl,
    String location,
    String websiteUrl,
    long followerCount,
    long followingCount,
    boolean followedByCurrentUser
) {}
