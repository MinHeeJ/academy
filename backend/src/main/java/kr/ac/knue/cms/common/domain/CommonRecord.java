package kr.ac.knue.cms.common.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CommonRecord(
        UUID recordId,
        String resourceType,
        String businessKey,
        String title,
        String status,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        int sortOrder,
        String payload,
        String versionStatus,
        OffsetDateTime updatedAt
) {
}
