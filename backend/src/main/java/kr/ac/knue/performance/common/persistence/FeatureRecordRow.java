package kr.ac.knue.performance.common.persistence;

import java.time.OffsetDateTime;

public record FeatureRecordRow(Long recordId, String featureKey, String businessId, String title, String status, String ownerName, String sourceId, String payloadJson, OffsetDateTime updatedAt) {}
