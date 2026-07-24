package kr.ac.knue.cms.common.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserRow(
        UUID userId,
        String employeeNo,
        String loginId,
        String fullName,
        String departmentName,
        String positionName,
        String employmentStatus,
        boolean systemEnabled,
        LocalDate retiredOn,
        OffsetDateTime lastSyncedAt,
        String roles
) {
}
