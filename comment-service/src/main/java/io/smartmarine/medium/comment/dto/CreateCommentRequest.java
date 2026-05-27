package io.smartmarine.medium.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCommentRequest(
    @NotBlank UUID articleId,
    UUID articleAuthorId,
    UUID parentId,
    @NotBlank @Size(max = 5000) String body
) {}
