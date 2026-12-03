package com.ola.tms.repository;

import com.ola.tms.domain.Assignment;
import com.ola.tms.domain.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findAllByTask_Id(Long taskId);

    List<Assignment> findAllByDriver_Id(Long driverId);

    /**
     * Any active (PENDING or ACCEPTED) assignment for this driver whose task's
     * scheduledTime falls inside the given window. Used to prevent double-booking.
     */
    @Query("""
           select count(a) > 0
           from Assignment a
           where a.driver.id = :driverId
             and a.status in (com.ola.tms.domain.AssignmentStatus.PENDING,
                              com.ola.tms.domain.AssignmentStatus.ACCEPTED)
             and a.task.scheduledTime between :from and :to
           """)
    boolean driverHasConflict(@Param("driverId") Long driverId,
                              @Param("from") Instant from,
                              @Param("to") Instant to);

    @Query("""
           select count(a) > 0
           from Assignment a
           where a.taxi.id = :taxiId
             and a.status in (com.ola.tms.domain.AssignmentStatus.PENDING,
                              com.ola.tms.domain.AssignmentStatus.ACCEPTED)
             and a.task.scheduledTime between :from and :to
           """)
    boolean taxiHasConflict(@Param("taxiId") Long taxiId,
                            @Param("from") Instant from,
                            @Param("to") Instant to);

    long countByTask_IdAndStatus(Long taskId, AssignmentStatus status);
}
