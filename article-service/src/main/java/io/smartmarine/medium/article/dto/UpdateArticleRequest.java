package io.smartmarine.medium.article.dto;

import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateArticleRequest(
    @Size(max = 200) String title,
    @Size(max = 500) String excerpt,
    String content,
    @Size(max = 512) String coverImageUrl,
    Set<String> tags
) {}
