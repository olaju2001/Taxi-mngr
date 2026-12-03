package com.ola.tms.service;

import com.ola.tms.domain.Task;
import com.ola.tms.repository.TaskRepository;
import com.ola.tms.service.external.ExternalRequest;
import com.ola.tms.service.external.ExternalRequestClient;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TaskPullServiceTest {

    private final ExternalRequestClient client = mock(ExternalRequestClient.class);
    private final TaskRepository repo = mock(TaskRepository.class);
    private final TaskPullService service = new TaskPullService(client, repo);

    @Test
    void pull_isIdempotent_byExternalId() {
        Instant t = Instant.parse("2026-12-05T08:00:00Z");
        when(client.fetchNew()).thenReturn(List.of(
                new ExternalRequest("ext-1", "A", "B", t, 2),
                new ExternalRequest("ext-2", "C", "D", t, 3)
        ));
        when(repo.existsByExternalId("ext-1")).thenReturn(true);
        when(repo.existsByExternalId("ext-2")).thenReturn(false);

        TaskPullService.PullResult result = service.pull();

        assertThat(result.created()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(1);
        verify(repo, times(1)).save(any(Task.class));
    }

    @Test
    void pull_createsAllWhenNoneExist() {
        Instant t = Instant.parse("2026-12-05T08:00:00Z");
        when(client.fetchNew()).thenReturn(List.of(
                new ExternalRequest("ext-1", "A", "B", t, 2),
                new ExternalRequest("ext-2", "C", "D", t, 3)
        ));
        when(repo.existsByExternalId(anyString())).thenReturn(false);

        TaskPullService.PullResult result = service.pull();

        assertThat(result.created()).isEqualTo(2);
        assertThat(result.skipped()).isZero();
        verify(repo, times(2)).save(any(Task.class));
    }
}
