package com.ola.tms.service;

import com.ola.tms.domain.*;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.exception.NotFoundException;
import com.ola.tms.repository.AssignmentRepository;
import com.ola.tms.repository.DriverRepository;
import com.ola.tms.repository.TaskRepository;
import com.ola.tms.repository.TaxiRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AssignmentServiceTest {

    private final TaskRepository taskRepo = mock(TaskRepository.class);
    private final DriverRepository driverRepo = mock(DriverRepository.class);
    private final TaxiRepository taxiRepo = mock(TaxiRepository.class);
    private final AssignmentRepository assignmentRepo = mock(AssignmentRepository.class);

    private final AssignmentService service =
            new AssignmentService(taskRepo, driverRepo, taxiRepo, assignmentRepo);

    private Task task;
    private Driver driver;
    private Taxi taxi;

    @BeforeEach
    void setup() throws Exception {
        task = new Task("ext-1", "A", "B",
                Instant.parse("2026-12-05T08:00:00Z"), 3);
        setId(task, 10L);
        driver = new Driver("Lena", "Meier", "DL-100");
        setId(driver, 1L);
        taxi = new Taxi("HB-AB-101", "SEDAN", 4);
        setId(taxi, 2L);

        when(taskRepo.findById(10L)).thenReturn(Optional.of(task));
        when(driverRepo.findById(1L)).thenReturn(Optional.of(driver));
        when(taxiRepo.findById(2L)).thenReturn(Optional.of(taxi));
        when(assignmentRepo.save(any(Assignment.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void assign_marksTaskAssigned_andCreatesPending() {
        service.assign(10L, List.of(new AssignmentService.Pair(1L, 2L)));

        assertThat(task.getStatus()).isEqualTo(TaskStatus.ASSIGNED);
        verify(assignmentRepo).save(any(Assignment.class));
    }

    @Test
    void assign_rejectsWhenDriverAlreadyBooked() {
        when(assignmentRepo.driverHasConflict(eq(1L), any(), any())).thenReturn(true);

        assertThatThrownBy(() ->
                service.assign(10L, List.of(new AssignmentService.Pair(1L, 2L))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Driver 1");
    }

    @Test
    void assign_rejectsWhenTaxiAlreadyBooked() {
        when(assignmentRepo.taxiHasConflict(eq(2L), any(), any())).thenReturn(true);

        assertThatThrownBy(() ->
                service.assign(10L, List.of(new AssignmentService.Pair(1L, 2L))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Taxi 2");
    }

    @Test
    void assign_rejectsEmptyPairList() {
        assertThatThrownBy(() -> service.assign(10L, List.of()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void assign_rejectsWhenTaskIsCancelled() {
        task.setStatus(TaskStatus.CANCELLED);
        assertThatThrownBy(() ->
                service.assign(10L, List.of(new AssignmentService.Pair(1L, 2L))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void assign_throws404WhenTaskMissing() {
        when(taskRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() ->
                service.assign(99L, List.of(new AssignmentService.Pair(1L, 2L))))
                .isInstanceOf(NotFoundException.class);
    }

    /** Reflection hack to set the private id on a managed-entity mock. */
    private static void setId(Object entity, Long id) throws Exception {
        Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
