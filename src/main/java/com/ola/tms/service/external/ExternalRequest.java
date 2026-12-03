package com.ola.tms.service.external;

import java.time.Instant;

/**
 * DTO representing one request as it comes from the external system.
 */
public record ExternalRequest(
        String externalId,
        String addressFrom,
        String addressTo,
        Instant scheduledTime,
        int numberOfPersons
) {}
