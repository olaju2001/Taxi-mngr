package com.ola.tms.web.dto;

import jakarta.validation.constraints.NotNull;

public record AssignPair(
        @NotNull Long driverId,
        @NotNull Long taxiId
) {}
