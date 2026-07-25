package kr.ac.knue.cms.catalog;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kr.ac.knue.cms.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
    private final CatalogMapper mapper;
    private final ObjectMapper objectMapper;

    public CatalogService(CatalogMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> list(String operationId, String keyword, String filter, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page는 0 이상, size는 1~100 범위여야 합니다.");
        }
        List<Map<String, Object>> items = mapper.selectRecords(operationId, keyword, filter, size, page * size).stream()
            .map(this::parsePayload)
            .toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("operationId", operationId);
        result.put("items", items);
        result.put("page", page);
        result.put("size", size);
        result.put("totalElements", items.size());
        result.put("state", items.isEmpty() ? "empty" : "success");
        return result;
    }

    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("service", "cms-common-foundation");
        result.put("database", "postgresql");
        result.put("version", "0.1.0");
        result.put("timestamp", OffsetDateTime.now().toString());
        return result;
    }

    @Transactional
    public Map<String, Object> updateCodeUsage(String codeId, Map<String, Object> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        String reason = String.valueOf(body.getOrDefault("reason", "상태 변경 사유 미입력"));
        int updated = mapper.updateCodeUsage(codeId, active, reason);
        if (updated == 0) {
            throw new NotFoundException("코드를 찾을 수 없습니다.");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("codeId", codeId);
        result.put("active", active);
        result.put("usageStatus", active ? "ACTIVE" : "DISABLED");
        result.put("reason", reason);
        result.put("state", "success");
        return result;
    }

    @Transactional
    public Map<String, Object> deleteAttachment(String fileId, Map<String, Object> body) {
        String reason = String.valueOf(body.getOrDefault("reason", "삭제 사유 미입력"));
        int updated = mapper.logicalDeleteFile(fileId, reason);
        if (updated == 0) {
            throw new NotFoundException("첨부파일을 찾을 수 없습니다.");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fileId", fileId);
        result.put("deleted", true);
        result.put("deleteType", "LOGICAL_ONLY");
        result.put("reason", reason);
        result.put("storageVisible", false);
        return result;
    }

    @Transactional
    public Map<String, Object> create(String operationId, Map<String, Object> body) {
        if (body.containsKey("forceEvaluationScoring")) {
            throw new IllegalArgumentException("평가자료 생성·점수산출 업무 로직은 공통 배치 기반 범위 밖입니다.");
        }
        String key = UUID.randomUUID().toString();
        Map<String, Object> payload = new LinkedHashMap<>(body);
        payload.put("id", key);
        payload.put("operationId", operationId);
        payload.put("status", body.containsKey("errorRows") && Number.class.isAssignableFrom(body.get("errorRows").getClass()) && ((Number) body.get("errorRows")).intValue() > 0 ? "REJECTED_WITH_ERRORS" : "REQUESTED");
        if ("createExcelUpload".equals(operationId) && "REJECTED_WITH_ERRORS".equals(payload.get("status"))) {
            payload.put("savedRows", 0);
        }
        String json = writePayload(payload);
        mapper.insertMutationRecord(operationId, key, json, json);
        return payload;
    }

    private Map<String, Object> parsePayload(CatalogRecord record) {
        try {
            return objectMapper.readValue(record.payload(), new TypeReference<>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("DB JSON payload 파싱 실패");
        }
    }

    private String writePayload(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception exception) {
            throw new IllegalStateException("DB JSON payload 생성 실패");
        }
    }
}
