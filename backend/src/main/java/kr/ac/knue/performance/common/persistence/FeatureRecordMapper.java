package kr.ac.knue.performance.common.persistence;

import org.apache.ibatis.annotations.*;
import java.util.List;

public interface FeatureRecordMapper {
    @SelectProvider(type = SqlProvider.class, method = "selectRecords")
    List<FeatureRecordRow> selectRecords(@Param("tableName") String tableName, @Param("idColumn") String idColumn, @Param("featureKey") String featureKey, @Param("sourceId") String sourceId, @Param("q") String q, @Param("from") String from, @Param("to") String to, @Param("size") int size, @Param("offset") int offset);

    @SelectProvider(type = SqlProvider.class, method = "countRecords")
    long countByFeature(@Param("tableName") String tableName, @Param("featureKey") String featureKey);

    @SelectProvider(type = SqlProvider.class, method = "findByBusinessId")
    FeatureRecordRow findByBusinessId(@Param("tableName") String tableName, @Param("idColumn") String idColumn, @Param("featureKey") String featureKey, @Param("sourceId") String sourceId, @Param("businessId") String businessId);

    @InsertProvider(type = SqlProvider.class, method = "insertRecord")
    void insert(@Param("tableName") String tableName, @Param("featureKey") String featureKey, @Param("businessId") String businessId, @Param("title") String title, @Param("status") String status, @Param("ownerName") String ownerName, @Param("sourceId") String sourceId, @Param("payloadJson") String payloadJson, @Param("actor") String actor);

    @UpdateProvider(type = SqlProvider.class, method = "updateRecord")
    int update(@Param("tableName") String tableName, @Param("featureKey") String featureKey, @Param("businessId") String businessId, @Param("title") String title, @Param("status") String status, @Param("ownerName") String ownerName, @Param("sourceId") String sourceId, @Param("payloadJson") String payloadJson, @Param("actor") String actor);

    @Insert("INSERT INTO audit_log(audit_type,request_id,target_table,target_key,action_code,before_value,after_value,actor_id,reason,result_code) VALUES(#{auditType},#{requestId},#{targetTable},#{targetKey},#{actionCode},#{beforeValue},#{afterValue},#{actor},#{reason},#{resultCode})")
    void insertAudit(@Param("auditType") String auditType, @Param("requestId") String requestId, @Param("targetTable") String targetTable, @Param("targetKey") String targetKey, @Param("actionCode") String actionCode, @Param("beforeValue") String beforeValue, @Param("afterValue") String afterValue, @Param("actor") String actor, @Param("reason") String reason, @Param("resultCode") String resultCode);

    @UpdateProvider(type = SqlProvider.class, method = "logicalDelete")
    int logicalDelete(@Param("tableName") String tableName, @Param("featureKey") String featureKey, @Param("businessId") String businessId, @Param("actor") String actor);
}
