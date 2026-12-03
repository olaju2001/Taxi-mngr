package com.ola.tms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tasks",
       indexes = {@Index(name = "idx_task_external_id", columnList = "externalId", unique = true),
                  @Index(name = "idx_task_scheduled", columnList = "scheduledTime")})
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String externalId;

    @Column(nullable = false)
    private String addressFrom;

    @Column(nullable = false)
    private String addressTo;

    @Column(nullable = false)
    private Instant scheduledTime;

    @Column(nullable = false)
    private int numberOfPersons;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.OPEN;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected Task() {}

    public Task(String externalId, String addressFrom, String addressTo,
                Instant scheduledTime, int numberOfPersons) {
        this.externalId = externalId;
        this.addressFrom = addressFrom;
        this.addressTo = addressTo;
        this.scheduledTime = scheduledTime;
        this.numberOfPersons = numberOfPersons;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getAddressFrom() { return addressFrom; }
    public String getAddressTo() { return addressTo; }
    public Instant getScheduledTime() { return scheduledTime; }
    public int getNumberOfPersons() { return numberOfPersons; }
    public TaskStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
