package com.ola.tms.service;

import com.ola.tms.domain.Assignment;
import com.ola.tms.domain.AssignmentStatus;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.exception.NotFoundException;
import com.ola.tms.repository.AssignmentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Operations initiated by the driver: listing own assignments and accepting one.
 */
@Service
public class DriverAssignmentService {

    private final AssignmentRepository assignmentRepository;

    public DriverAssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    public List<Assignment> listForDriver(Long driverId) {
        return assignmentRepository.findAllByDriver_Id(driverId);
    }

    @Transactional
    public Assignment accept(Long assignmentId, Long callerDriverId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException(
                        "Assignment " + assignmentId + " not found."));

        if (!assignment.getDriver().getId().equals(callerDriverId)) {
            throw new AccessDeniedException(
                    "Driver " + callerDriverId + " cannot accept this assignment.");
        }
        if (assignment.getStatus() != AssignmentStatus.PENDING) {
            throw new ConflictException(
                    "Assignment " + assignmentId + " is " + assignment.getStatus() +
                    ", only PENDING assignments can be accepted.");
        }

        assignment.accept();
        return assignment;
    }
}
