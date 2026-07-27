package kr.ac.knue.performance.common.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.ac.knue.performance.common.domain.*;
import kr.ac.knue.performance.common.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class FeatureService {
    private final FeatureRecordMapper mapper;
    private final ObjectMapper objectMapper;
    public FeatureService(FeatureRecordMapper mapper, ObjectMapper objectMapper) { this.mapper = mapper; this.objectMapper = objectMapper; }
    public Map<String,Object> list(FeatureCatalog.FeatureDefinition feature, String q, String from, String to, int page, int size) {
        validateTable(feature);
        int boundedSize = Math.max(1, Math.min(size, 100));
        int offset = Math.max(0, page) * boundedSize;
        List<FeatureRecord> items = mapper.selectRecords(feature.tableName(), feature.idColumn(), feature.featureKey(), feature.sourceId(), blank(q), blank(from), blank(to), boundedSize, offset).stream().map(this::toDomain).toList();
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("items", items); data.put("page", page); data.put("size", boundedSize); data.put("total", mapper.countByFeature(feature.tableName(), feature.featureKey()));
        return data;
    }
    @Transactional
    public FeatureRecord save(FeatureCatalog.FeatureDefinition feature, FeatureMutationRequest request, String actor, String requestId) {
        validateTable(feature);
        FeatureRecordRow before = mapper.findByBusinessId(feature.tableName(), feature.idColumn(), feature.featureKey(), feature.sourceId(), request.businessId());
        String status = request.status()==null||request.status().isBlank()?"ACTIVE":request.status();
        String payloadJson = json(request.payload()==null?Map.of():request.payload());
        if (before == null) {
            mapper.insert(feature.tableName(), feature.featureKey(), request.businessId(), request.title(), status, actor, feature.sourceId(), payloadJson, actor);
        } else {
            mapper.update(feature.tableName(), feature.featureKey(), request.businessId(), request.title(), status, actor, feature.sourceId(), payloadJson, actor);
        }
        FeatureRecordRow after = mapper.findByBusinessId(feature.tableName(), feature.idColumn(), feature.featureKey(), feature.sourceId(), request.businessId());
        mapper.insertAudit("BUSINESS", requestId, feature.tableName(), request.businessId(), "UPSERT", json(row(before)), json(row(after)), actor, request.changeReason(), "SUCCESS");
        return toDomain(after);
    }
    @Transactional
    public Map<String,Object> logicalDelete(FeatureCatalog.FeatureDefinition feature, String businessId, String reason, String actor, String requestId) {
        validateTable(feature);
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("삭제 사유는 필수입니다.");
        FeatureRecordRow before = mapper.findByBusinessId(feature.tableName(), feature.idColumn(), feature.featureKey(), feature.sourceId(), businessId);
        if (mapper.logicalDelete(feature.tableName(), feature.featureKey(), businessId, actor) == 0) throw new ResourceNotFoundException("대상을 찾을 수 없습니다.");
        mapper.insertAudit("BUSINESS", requestId, feature.tableName(), businessId, "DELETE", json(row(before)), "{}", actor, reason, "SUCCESS");
        return Map.of("businessId", businessId, "deleted", true);
    }
    @Transactional
    public Map<String,Object> uploadExcel(ExcelUploadRequest request, String actor, String requestId) {
        List<Map<String,Object>> rows = request.rows()==null?List.of():request.rows();
        List<Map<String,Object>> errors = rows.stream().filter(r -> r.values().stream().anyMatch(v -> v == null || v.toString().isBlank())).map(r -> Map.of("row", r, "errorCode", "REQUIRED", "message", "필수값 누락으로 전체 반영하지 않았습니다.")).toList();
        Map<String,Object> payload = new LinkedHashMap<>();
        payload.put("templateCode", request.templateCode()); payload.put("fileName", request.fileName()); payload.put("totalRows", rows.size()); payload.put("errorRows", errors.size()); payload.put("errors", errors);
        FeatureCatalog.FeatureDefinition excelFeature = new FeatureCatalog().resolve("/api/excel-uploads");
        FeatureRecord saved = save(excelFeature, new FeatureMutationRequest("EXCEL-"+System.currentTimeMillis(), request.fileName(), errors.isEmpty()?"VALIDATED":"REJECTED", request.changeReason(), payload), actor, requestId);
        return Map.of("job", saved, "applied", errors.isEmpty(), "errors", errors);
    }
    @Transactional
    public Map<String,Object> executeBatch(FeatureCatalog.FeatureDefinition feature, BatchExecutionRequest request, String actor, String requestId) {
        Map<String,Object> payload = new LinkedHashMap<>();
        payload.put("batchCode", request.batchCode());
        payload.put("action", request.action());
        payload.put("parameters", request.parameters()==null?Map.of():request.parameters());
        payload.put("result", "업무 처리 로직은 범위 밖이며 실행 이력만 기록했습니다.");
        FeatureRecord saved = save(feature, new FeatureMutationRequest("BATCH-"+System.nanoTime(), request.batchCode()+" "+request.action(), "REQUESTED", request.reason(), payload), actor, requestId);
        return Map.of("execution", saved, "businessLogicExecuted", false);
    }
    private void validateTable(FeatureCatalog.FeatureDefinition feature) {
        if (!feature.tableName().matches("[a-z_][a-z0-9_]*") || !feature.idColumn().matches("[a-z_][a-z0-9_]*")) {
            throw new IllegalArgumentException("허용되지 않은 DB 테이블 계약입니다.");
        }
    }
    private String blank(String v) { return v==null||v.isBlank()?null:v; }
    private FeatureRecord toDomain(FeatureRecordRow r) { return new FeatureRecord(r.recordId(), r.featureKey(), r.businessId(), r.title(), r.status(), r.ownerName(), r.sourceId(), parse(r.payloadJson()), r.updatedAt()); }
    private Map<String,Object> row(FeatureRecordRow r) { if (r==null) return Map.of(); Map<String,Object> m = new LinkedHashMap<>(); m.put("businessId", r.businessId()); m.put("title", r.title()); m.put("status", r.status()); m.put("payload", parse(r.payloadJson())); return m; }
    private Map<String,Object> parse(String s) { try { return s==null||s.isBlank()?Map.of():objectMapper.readValue(s, new TypeReference<>(){}); } catch (Exception e) { return Map.of("raw", "unreadable"); } }
    private String json(Object o) { try { return objectMapper.writeValueAsString(o); } catch (JsonProcessingException e) { throw new IllegalArgumentException("JSON 변환 실패"); } }
}
