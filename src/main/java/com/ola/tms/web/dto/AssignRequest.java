package com.ola.tms.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AssignRequest(
        @NotEmpty @Valid List<AssignPair> pairs
) {}
