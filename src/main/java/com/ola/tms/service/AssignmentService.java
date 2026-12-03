package com.ola.tms.service;

import com.ola.tms.domain.*;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.exception.NotFoundException;
import com.ola.tms.repository.AssignmentRepository;
import com.ola.tms.repository.DriverRepository;
import com.ola.tms.repository.TaskRepository;
import com.ola.tms.repository.TaxiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates assignments for a task, preventing double-booking of drivers or taxis
 * within an overlapping time window.
 */
@Service
public class AssignmentService {

    /** Simple time window around scheduledTime used for the overlap check. */
    private static final Duration WINDOW = Duration.ofHours(1);

    private final TaskRepository taskRepository;
    private final DriverRepository driverRepository;
    private final TaxiRepository taxiRepository;
    private final AssignmentRepository assignmentRepository;

    public AssignmentService(TaskRepository taskRepository,
                             DriverRepository driverRepository,
                             TaxiRepository taxiRepository,
                             AssignmentRepository assignmentRepository) {
        this.taskRepository = taskRepository;
        this.driverRepository = driverRepository;
        this.taxiRepository = taxiRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public record Pair(Long driverId, Long taxiId) {}

    @Transactional
    public List<Assignment> assign(Long taskId, List<Pair> pairs) {
        if (pairs == null || pairs.isEmpty()) {
            throw new ConflictException("At least one (driver, taxi) pair is required.");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task " + taskId + " not found."));

        if (task.getStatus() != TaskStatus.OPEN && task.getStatus() != TaskStatus.ASSIGNED) {
            throw new ConflictException(
                    "Task " + taskId + " is " + task.getStatus() + ", cannot be assigned.");
        }

        Instant from = task.getScheduledTime().minus(WINDOW);
        Instant to   = task.getScheduledTime().plus(WINDOW);

        List<Assignment> created = new ArrayList<>();
        for (Pair pair : pairs) {
            Driver driver = driverRepository.findById(pair.driverId())
                    .orElseThrow(() -> new NotFoundException(
                            "Driver " + pair.driverId() + " not found."));
            Taxi taxi = taxiRepository.findById(pair.taxiId())
                    .orElseThrow(() -> new NotFoundException(
                            "Taxi " + pair.taxiId() + " not found."));

            if (assignmentRepository.driverHasConflict(driver.getId(), from, to)) {
                throw new ConflictException(
                        "Driver " + driver.getId() + " is already booked around that time.");
            }
            if (assignmentRepository.taxiHasConflict(taxi.getId(), from, to)) {
                throw new ConflictException(
                        "Taxi " + taxi.getId() + " is already booked around that time.");
            }

            created.add(assignmentRepository.save(new Assignment(task, driver, taxi)));
        }

        task.setStatus(TaskStatus.ASSIGNED);
        return created;
    }
}
