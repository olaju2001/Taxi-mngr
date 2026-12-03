package com.ola.tms.web.dto;

import com.ola.tms.domain.Assignment;
import com.ola.tms.domain.AssignmentStatus;

import java.time.Instant;

public record AssignmentDto(
        Long id,
        Long taskId,
        Long driverId,
        Long taxiId,
        AssignmentStatus status,
        Instant assignedAt,
        Instant acceptedAt
) {
    public static AssignmentDto from(Assignment a) {
        return new AssignmentDto(
                a.getId(),
                a.getTask().getId(),
                a.getDriver().getId(),
                a.getTaxi().getId(),
                a.getStatus(),
                a.getAssignedAt(),
                a.getAcceptedAt()
        );
    }
}
