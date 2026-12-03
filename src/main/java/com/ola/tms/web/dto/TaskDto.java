package com.ola.tms.web.dto;

import com.ola.tms.domain.Task;
import com.ola.tms.domain.TaskStatus;

import java.time.Instant;
import java.util.List;

public record TaskDto(
        Long id,
        String externalId,
        String addressFrom,
        String addressTo,
        Instant scheduledTime,
        int numberOfPersons,
        TaskStatus status,
        List<AssignmentDto> assignments
) {
    public static TaskDto from(Task t, List<AssignmentDto> assignments) {
        return new TaskDto(
                t.getId(),
                t.getExternalId(),
                t.getAddressFrom(),
                t.getAddressTo(),
                t.getScheduledTime(),
                t.getNumberOfPersons(),
                t.getStatus(),
                assignments
        );
    }
}
