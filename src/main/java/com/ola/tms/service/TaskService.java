package com.ola.tms.service;

import com.ola.tms.domain.Assignment;
import com.ola.tms.domain.AssignmentStatus;
import com.ola.tms.domain.Task;
import com.ola.tms.domain.TaskStatus;
import com.ola.tms.exception.ConflictException;
import com.ola.tms.exception.NotFoundException;
import com.ola.tms.repository.AssignmentRepository;
import com.ola.tms.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dispatcher-facing operations on tasks: list, detail, cancel.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;

    public TaskService(TaskRepository taskRepository,
                       AssignmentRepository assignmentRepository) {
        this.taskRepository = taskRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public List<Task> listAll() {
        return taskRepository.findAllOrderedBySchedule();
    }

    public Task getById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task " + id + " not found."));
    }

    public List<Assignment> assignmentsOf(Long taskId) {
        return assignmentRepository.findAllByTask_Id(taskId);
    }

    @Transactional
    public Task cancel(Long taskId) {
        Task task = getById(taskId);
        if (task.getStatus() != TaskStatus.OPEN && task.getStatus() != TaskStatus.ASSIGNED) {
            throw new ConflictException(
                    "Task " + taskId + " is " + task.getStatus() + ", cannot be cancelled.");
        }
        long accepted = assignmentRepository.countByTask_IdAndStatus(taskId, AssignmentStatus.ACCEPTED);
        if (accepted > 0) {
            throw new ConflictException(
                    "Task " + taskId + " has accepted assignments, cannot be cancelled.");
        }
        // Cancel all pending assignments with the task.
        assignmentRepository.findAllByTask_Id(taskId).forEach(Assignment::cancel);
        task.setStatus(TaskStatus.CANCELLED);
        return task;
    }
}
