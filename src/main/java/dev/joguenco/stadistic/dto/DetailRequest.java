package dev.joguenco.stadistic.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

public record DetailRequest(
        @NotNull(message = "Date cannot be null") Date date,
        @NotNull(message = "Status code cannot be null") Long statusCode,
        String userAgent,
        String ip,
        String value) {}
