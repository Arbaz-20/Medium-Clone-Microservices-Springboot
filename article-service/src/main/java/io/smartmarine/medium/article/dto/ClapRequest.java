package io.smartmarine.medium.article.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ClapRequest(@Min(1) @Max(50) int count) {}
