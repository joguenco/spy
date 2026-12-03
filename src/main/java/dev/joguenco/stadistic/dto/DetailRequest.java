package dev.joguenco.stadistic.dto;

import jakarta.validation.constraints.NotNull;

public record DetailRequest(
        @NotNull(message = "Status code cannot be null") Long statusCode,
        String userAgent,
        String ip,
        String value) {}
