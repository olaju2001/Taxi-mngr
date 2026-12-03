package com.ola.tms.web;

import com.ola.tms.domain.Task;
import com.ola.tms.service.AssignmentService;
import com.ola.tms.service.TaskPullService;
import com.ola.tms.service.TaskService;
import com.ola.tms.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Dispatcher operations on tasks.")
public class TaskController {

    private final TaskService taskService;
    private final TaskPullService taskPullService;
    private final AssignmentService assignmentService;

    public TaskController(TaskService taskService,
                          TaskPullService taskPullService,
                          AssignmentService assignmentService) {
        this.taskService = taskService;
        this.taskPullService = taskPullService;
        this.assignmentService = assignmentService;
    }

    @PostMapping("/pull")
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "Pull new tasks from the external request system (idempotent).")
    public PullResponse pull() {
        TaskPullService.PullResult r = taskPullService.pull();
        return new PullResponse(r.created(), r.skipped());
    }

    @GetMapping
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "List all tasks ordered by scheduled time.")
    public List<TaskDto> list() {
        return taskService.listAll().stream()
                .map(t -> TaskDto.from(t,
                        taskService.assignmentsOf(t.getId()).stream()
                                .map(AssignmentDto::from).toList()))
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "Task detail with its assignments.")
    public TaskDto detail(@PathVariable Long id) {
        Task t = taskService.getById(id);
        return TaskDto.from(t,
                taskService.assignmentsOf(id).stream()
                        .map(AssignmentDto::from).toList());
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "Assign a task to one or more (driver, taxi) pairs.")
    public List<AssignmentDto> assign(@PathVariable Long id,
                                      @Valid @RequestBody AssignRequest request) {
        List<AssignmentService.Pair> pairs = request.pairs().stream()
                .map(p -> new AssignmentService.Pair(p.driverId(), p.taxiId()))
                .toList();
        return assignmentService.assign(id, pairs).stream()
                .map(AssignmentDto::from).toList();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "Cancel an OPEN or ASSIGNED task (no ACCEPTED assignments).")
    public ResponseEntity<TaskDto> cancel(@PathVariable Long id) {
        Task t = taskService.cancel(id);
        return ResponseEntity.ok(TaskDto.from(t,
                taskService.assignmentsOf(id).stream()
                        .map(AssignmentDto::from).toList()));
    }
}
