package dev.joguenco.statistic.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record StatisticRequest(
        @NotBlank(message = "User ID cannot be blank") String userId,
        @NotBlank(message = "User name cannot be blank") String userName,
        @NotBlank(message = "Application cannot be blank") String application,
        @Valid List<DetailRequest> details) {}
