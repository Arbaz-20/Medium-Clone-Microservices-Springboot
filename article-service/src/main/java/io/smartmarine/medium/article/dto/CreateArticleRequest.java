package io.smartmarine.medium.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateArticleRequest(
    @NotBlank @Size(max = 200) String title,
    @Size(max = 500) String excerpt,
    @NotBlank String content,
    @Size(max = 512) String coverImageUrl,
    Set<String> tags
) {}
