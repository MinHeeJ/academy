package kr.ac.knue.performance.common.domain;

import java.time.OffsetDateTime;
import java.util.Map;

public record FeatureRecord(Long recordId, String featureKey, String businessId, String title, String status, String ownerName, String sourceId, Map<String,Object> payload, OffsetDateTime updatedAt) {}
