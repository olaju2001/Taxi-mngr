package com.ola.tms.service;

import com.ola.tms.domain.*;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.repository.AssignmentRepository;
import com.ola.tms.repository.TaskRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private final TaskRepository taskRepo = mock(TaskRepository.class);
    private final AssignmentRepository assignmentRepo = mock(AssignmentRepository.class);
    private final TaskService service = new TaskService(taskRepo, assignmentRepo);

    @Test
    void cancel_setsStatusCancelled_whenNoAcceptedAssignments() throws Exception {
        Task task = new Task("ext-1", "A", "B",
                Instant.parse("2026-12-05T08:00:00Z"), 3);
        setId(task, 10L);
        when(taskRepo.findById(10L)).thenReturn(Optional.of(task));
        when(assignmentRepo.countByTask_IdAndStatus(eq(10L), eq(AssignmentStatus.ACCEPTED)))
                .thenReturn(0L);
        when(assignmentRepo.findAllByTask_Id(10L)).thenReturn(java.util.List.of());

        Task cancelled = service.cancel(10L);

        assertThat(cancelled.getStatus()).isEqualTo(TaskStatus.CANCELLED);
    }

    @Test
    void cancel_rejectsWhenAnyAssignmentIsAccepted() throws Exception {
        Task task = new Task("ext-1", "A", "B",
                Instant.parse("2026-12-05T08:00:00Z"), 3);
        setId(task, 10L);
        when(taskRepo.findById(10L)).thenReturn(Optional.of(task));
        when(assignmentRepo.countByTask_IdAndStatus(eq(10L), eq(AssignmentStatus.ACCEPTED)))
                .thenReturn(1L);

        assertThatThrownBy(() -> service.cancel(10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("accepted assignments");
    }

    private static void setId(Object entity, Long id) throws Exception {
        Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
