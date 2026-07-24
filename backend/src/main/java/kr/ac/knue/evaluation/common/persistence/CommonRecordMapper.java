package kr.ac.knue.evaluation.common.persistence;

import java.util.List;
import kr.ac.knue.evaluation.common.domain.CommonRecord;
import kr.ac.knue.evaluation.common.support.JsonbTypeHandler;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CommonRecordMapper {
    @SelectProvider(type = CommonRecordSqlProvider.class, method = "selectRecords")
    @Results(id = "CommonRecordResult", value = {
        @Result(column = "canonical_id", property = "canonicalId"),
        @Result(column = "source_id", property = "sourceId"),
        @Result(column = "entity_name", property = "entityName"),
        @Result(column = "business_key", property = "businessKey"),
        @Result(column = "display_order", property = "displayOrder"),
        @Result(column = "use_yn", property = "useYn"),
        @Result(column = "payload", property = "payload", typeHandler = JsonbTypeHandler.class),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<CommonRecord> selectRecords(@Param("tableName") String tableName, @Param("filter") String filter, @Param("limit") int limit, @Param("offset") int offset);

    @SelectProvider(type = CommonRecordSqlProvider.class, method = "countRecords")
    int countRecords(@Param("tableName") String tableName, @Param("filter") String filter);

    @Update("UPDATE code_detail SET use_yn = #{useYn}, status = CASE WHEN #{useYn} THEN 'ACTIVE' ELSE 'INACTIVE' END, payload = payload || jsonb_build_object('enabled', #{useYn}, 'validTo', #{validTo}, 'auditReason', #{reason}, 'storagePathHidden', true), updated_by = #{actor}, updated_at = now(), version = version + 1 WHERE business_key = #{codeId} OR payload->>'codeId' = #{codeId}")
    int updateCodeUsage(@Param("codeId") String codeId, @Param("useYn") boolean useYn, @Param("validTo") String validTo, @Param("reason") String reason, @Param("actor") String actor);

    @Insert("INSERT INTO excel_upload_job (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by) VALUES ('REQ-030', NULL, 'Excel 업로드 처리', 'excel_upload_job', #{uploadId}, 0, #{status}, CAST(#{payload} AS jsonb), #{actor})")
    void insertExcelUpload(@Param("uploadId") String uploadId, @Param("status") String status, @Param("payload") String payload, @Param("actor") String actor);

    @Insert("INSERT INTO file_attachment (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by) VALUES ('REQ-031', NULL, '첨부파일 보안', 'file_attachment', #{fileId}, 0, #{status}, CAST(#{payload} AS jsonb), #{actor})")
    void insertFile(@Param("fileId") String fileId, @Param("status") String status, @Param("payload") String payload, @Param("actor") String actor);

    @Insert("INSERT INTO request_trace (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by) VALUES ('REQ-032', NULL, '서버 검증 및 요청 추적', 'request_trace', #{requestId}, 0, #{status}, CAST(#{payload} AS jsonb), #{actor})")
    void insertRequestTrace(@Param("requestId") String requestId, @Param("status") String status, @Param("payload") String payload, @Param("actor") String actor);

    @Insert("INSERT INTO audit_log (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by) VALUES ('REQ-027', NULL, '감사 및 변경 이력', 'audit_log', #{requestId}, 0, #{status}, CAST(#{payload} AS jsonb), #{actor})")
    void insertAuditLog(@Param("requestId") String requestId, @Param("status") String status, @Param("payload") String payload, @Param("actor") String actor);
}
