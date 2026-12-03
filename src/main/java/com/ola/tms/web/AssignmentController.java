package com.ola.tms.web;

import com.ola.tms.service.DriverAssignmentService;
import com.ola.tms.web.dto.AssignmentDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Driver assignments", description = "Operations the driver can perform.")
public class AssignmentController {

    private final DriverAssignmentService driverAssignmentService;

    public AssignmentController(DriverAssignmentService driverAssignmentService) {
        this.driverAssignmentService = driverAssignmentService;
    }

    @GetMapping("/drivers/{driverId}/assignments")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "List assignments of a given driver.")
    public List<AssignmentDto> listForDriver(@PathVariable Long driverId) {
        return driverAssignmentService.listForDriver(driverId).stream()
                .map(AssignmentDto::from).toList();
    }

    /**
     * Driver accepts an assignment. The driver id is passed as a header to keep the
     * sample simple; in production you'd derive it from the authenticated principal.
     */
    @PostMapping("/assignments/{id}/accept")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Driver accepts their assignment (PENDING → ACCEPTED).")
    public AssignmentDto accept(@PathVariable Long id,
                                @RequestHeader("X-Driver-Id") Long callerDriverId) {
        return AssignmentDto.from(driverAssignmentService.accept(id, callerDriverId));
    }
}
