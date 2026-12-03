package com.ola.tms.service;

import com.ola.tms.domain.*;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.repository.AssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DriverAssignmentServiceTest {

    private final AssignmentRepository repo = mock(AssignmentRepository.class);
    private final DriverAssignmentService service = new DriverAssignmentService(repo);

    private Assignment assignment;
    private Driver driver;

    @BeforeEach
    void setup() throws Exception {
        Task task = new Task("ext-1", "A", "B",
                Instant.parse("2026-12-05T08:00:00Z"), 3);
        setId(task, 10L);
        driver = new Driver("Lena", "Meier", "DL-100");
        setId(driver, 1L);
        Taxi taxi = new Taxi("HB-AB-101", "SEDAN", 4);
        setId(taxi, 2L);
        assignment = new Assignment(task, driver, taxi);
        setId(assignment, 100L);

        when(repo.findById(100L)).thenReturn(Optional.of(assignment));
    }

    @Test
    void accept_setsAcceptedAndAcceptedAt() {
        Assignment accepted = service.accept(100L, 1L);

        assertThat(accepted.getStatus()).isEqualTo(AssignmentStatus.ACCEPTED);
        assertThat(accepted.getAcceptedAt()).isNotNull();
    }

    @Test
    void accept_rejectsWhenCallerIsNotTheAssignedDriver() {
        assertThatThrownBy(() -> service.accept(100L, 999L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void accept_rejectsWhenAssignmentIsNotPending() {
        assignment.accept();           // transition to ACCEPTED first
        assertThatThrownBy(() -> service.accept(100L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ACCEPTED");
    }

    private static void setId(Object entity, Long id) throws Exception {
        Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
