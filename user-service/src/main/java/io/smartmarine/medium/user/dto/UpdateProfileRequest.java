package io.smartmarine.medium.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 120) String displayName,
    @Size(max = 2000) String bio,
    @Size(max = 512) String avatarUrl,
    @Size(max = 512) String coverUrl,
    @Size(max = 120) String location,
    @Size(max = 512) String websiteUrl
) {}
