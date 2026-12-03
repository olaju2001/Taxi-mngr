package com.ola.tms.repository;

import com.ola.tms.domain.Task;
import com.ola.tms.domain.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    boolean existsByExternalId(String externalId);

    Optional<Task> findByExternalId(String externalId);

    List<Task> findAllByStatus(TaskStatus status);

    @Query("select t from Task t order by t.scheduledTime asc")
    List<Task> findAllOrderedBySchedule();
}
