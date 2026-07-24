package kr.ac.knue.cms.common.api;

import java.time.OffsetDateTime;

public record MutationResult(String id, String status, OffsetDateTime changedAt) {
}
