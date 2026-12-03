package com.ola.tms.service;

import com.ola.tms.domain.Task;
import com.ola.tms.repository.TaskRepository;
import com.ola.tms.service.external.ExternalRequest;
import com.ola.tms.service.external.ExternalRequestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Triggers a pull from the external request system and stores new tasks
 * locally. Idempotent by {@code externalId} so duplicates are skipped.
 */
@Service
public class TaskPullService {

    private static final Logger log = LoggerFactory.getLogger(TaskPullService.class);

    private final ExternalRequestClient externalClient;
    private final TaskRepository taskRepository;

    public TaskPullService(ExternalRequestClient externalClient,
                           TaskRepository taskRepository) {
        this.externalClient = externalClient;
        this.taskRepository = taskRepository;
    }

    public record PullResult(int created, int skipped) {}

    @Transactional
    public PullResult pull() {
        List<ExternalRequest> incoming = externalClient.fetchNew();
        int created = 0;
        int skipped = 0;
        for (ExternalRequest r : incoming) {
            if (taskRepository.existsByExternalId(r.externalId())) {
                skipped++;
                continue;
            }
            Task task = new Task(r.externalId(), r.addressFrom(), r.addressTo(),
                                 r.scheduledTime(), r.numberOfPersons());
            taskRepository.save(task);
            created++;
        }
        log.info("Pull complete: created={} skipped={}", created, skipped);
        return new PullResult(created, skipped);
    }
}
