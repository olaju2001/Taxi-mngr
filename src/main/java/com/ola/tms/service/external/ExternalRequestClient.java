package com.ola.tms.service.external;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Stub for the external request system. In production this would be
 * a Feign / RestClient / WebClient call to the partner API.
 */
@Component
public class ExternalRequestClient {

    public List<ExternalRequest> fetchNew() {
        Instant now = Instant.now();
        return List.of(
                new ExternalRequest("ext-001",
                        "Marktplatz 1, Bremen", "Flughafen Bremen",
                        now.plus(2, ChronoUnit.HOURS), 3),
                new ExternalRequest("ext-002",
                        "Hauptbahnhof Bremen", "Universität Bremen",
                        now.plus(3, ChronoUnit.HOURS), 5),
                new ExternalRequest("ext-003",
                        "Schlachte 1", "Werder Stadion",
                        now.plus(5, ChronoUnit.HOURS), 2)
        );
    }
}
