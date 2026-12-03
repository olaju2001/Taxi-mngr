package com.ola.tms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "assignments",
       indexes = {@Index(name = "idx_assignment_driver_status", columnList = "driver_id, status"),
                  @Index(name = "idx_assignment_taxi_status",   columnList = "taxi_id, status"),
                  @Index(name = "idx_assignment_task",          columnList = "task_id")})
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taxi_id", nullable = false)
    private Taxi taxi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.PENDING;

    @Column(nullable = false)
    private Instant assignedAt = Instant.now();

    private Instant acceptedAt;

    protected Assignment() {}

    public Assignment(Task task, Driver driver, Taxi taxi) {
        this.task = task;
        this.driver = driver;
        this.taxi = taxi;
    }

    public void accept() {
        this.status = AssignmentStatus.ACCEPTED;
        this.acceptedAt = Instant.now();
    }

    public void cancel() {
        this.status = AssignmentStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public Task getTask() { return task; }
    public Driver getDriver() { return driver; }
    public Taxi getTaxi() { return taxi; }
    public AssignmentStatus getStatus() { return status; }
    public Instant getAssignedAt() { return assignedAt; }
    public Instant getAcceptedAt() { return acceptedAt; }
}
