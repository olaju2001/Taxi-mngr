package com.ola.tms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "taxis")
public class Taxi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String licensePlate;

    @Column(nullable = false)
    private String vehicleType;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Taxi() {}

    public Taxi(String licensePlate, String vehicleType, int capacity) {
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public String getLicensePlate() { return licensePlate; }
    public String getVehicleType() { return vehicleType; }
    public int getCapacity() { return capacity; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
