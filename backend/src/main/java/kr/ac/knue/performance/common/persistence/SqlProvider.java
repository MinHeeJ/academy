package kr.ac.knue.performance.common.persistence;

import java.util.Map;
import java.util.Set;

public final class SqlProvider {
    private static final Set<String> AUDIT_FEATURES = Set.of("privacy-access-logs", "business-audit-logs", "sensitive-access-logs", "permission-audit-logs");

    private SqlProvider() {}

    public static String selectRecords(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        String idColumn = safeIdentifier(params.get("idColumn"));
        String featureKey = String.valueOf(params.get("featureKey"));
        StringBuilder sql = new StringBuilder(selectProjection(tableName, idColumn, featureKey));
        appendWhere(sql, params, tableName, featureKey);
        sql.append(" ORDER BY updated_at DESC, record_id DESC LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    public static String countRecords(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        String featureKey = String.valueOf(params.get("featureKey"));
        StringBuilder sql = new StringBuilder("SELECT count(*) FROM ").append(tableName);
        appendCountWhere(sql, tableName, featureKey);
        return sql.toString();
    }

    public static String findByBusinessId(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        String idColumn = safeIdentifier(params.get("idColumn"));
        String featureKey = String.valueOf(params.get("featureKey"));
        StringBuilder sql = new StringBuilder(selectProjection(tableName, idColumn, featureKey));
        if ("common_feature_record".equals(tableName)) {
            sql.append(" WHERE feature_key = #{featureKey} AND business_id = #{businessId} AND deleted_at IS NULL");
        } else if ("audit_log".equals(tableName)) {
            sql.append(" WHERE target_key = #{businessId} AND audit_type = '").append(auditType(featureKey)).append("'");
        } else {
            sql.append(" WHERE business_id = #{businessId} AND deleted_at IS NULL");
        }
        return sql.toString();
    }

    public static String insertRecord(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        if ("common_feature_record".equals(tableName)) {
            return "INSERT INTO common_feature_record(feature_key,business_id,title,status,owner_name,source_id,payload,created_by,updated_by) VALUES(#{featureKey},#{businessId},#{title},#{status},#{ownerName},#{sourceId},#{payloadJson},#{actor},#{actor})";
        }
        if ("audit_log".equals(tableName)) {
            return "INSERT INTO audit_log(audit_type,request_id,target_table,target_key,action_code,before_value,after_value,actor_id,reason,result_code) VALUES('BUSINESS','manual-ui-change',#{featureKey},#{businessId},'UPSERT','{}',#{payloadJson},#{actor},#{title},#{status})";
        }
        return "INSERT INTO " + tableName + "(business_id,name,status,payload,created_by,updated_by) VALUES(#{businessId},#{title},#{status},#{payloadJson},#{actor},#{actor})";
    }

    public static String updateRecord(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        if ("common_feature_record".equals(tableName)) {
            return "UPDATE common_feature_record SET title=#{title}, status=#{status}, owner_name=#{ownerName}, source_id=#{sourceId}, payload=#{payloadJson}, updated_by=#{actor}, updated_at=CURRENT_TIMESTAMP WHERE feature_key=#{featureKey} AND business_id=#{businessId} AND deleted_at IS NULL";
        }
        if ("audit_log".equals(tableName)) {
            return "UPDATE audit_log SET after_value=#{payloadJson}, result_code=#{status} WHERE target_key=#{businessId} AND target_table=#{featureKey}";
        }
        return "UPDATE " + tableName + " SET name=#{title}, status=#{status}, payload=#{payloadJson}, updated_by=#{actor}, updated_at=CURRENT_TIMESTAMP WHERE business_id=#{businessId} AND deleted_at IS NULL";
    }

    public static String logicalDelete(Map<String,Object> params) {
        String tableName = safeIdentifier(params.get("tableName"));
        if ("common_feature_record".equals(tableName)) {
            return "UPDATE common_feature_record SET deleted_at=CURRENT_TIMESTAMP, deleted_by=#{actor}, status='DELETED', updated_at=CURRENT_TIMESTAMP, updated_by=#{actor} WHERE feature_key=#{featureKey} AND business_id=#{businessId} AND deleted_at IS NULL";
        }
        if ("audit_log".equals(tableName)) {
            return "UPDATE audit_log SET result_code='REJECTED' WHERE target_key=#{businessId} AND target_table=#{featureKey}";
        }
        return "UPDATE " + tableName + " SET deleted_at=CURRENT_TIMESTAMP, deleted_by=#{actor}, status='DELETED', updated_at=CURRENT_TIMESTAMP, updated_by=#{actor} WHERE business_id=#{businessId} AND deleted_at IS NULL";
    }

    private static String selectProjection(String tableName, String idColumn, String featureKey) {
        if ("common_feature_record".equals(tableName)) {
            return "SELECT record_id, feature_key, business_id, title, status, owner_name, source_id, payload AS payload_json, updated_at FROM common_feature_record";
        }
        if ("audit_log".equals(tableName)) {
            return "SELECT audit_id AS record_id, #{featureKey} AS feature_key, target_key AS business_id, concat(action_code, ' ', target_table) AS title, result_code AS status, actor_id AS owner_name, #{sourceId} AS source_id, after_value AS payload_json, created_at AS updated_at FROM audit_log";
        }
        return "SELECT " + idColumn + " AS record_id, #{featureKey} AS feature_key, business_id, name AS title, status, created_by AS owner_name, #{sourceId} AS source_id, payload AS payload_json, updated_at FROM " + tableName;
    }

    private static void appendWhere(StringBuilder sql, Map<String,Object> params, String tableName, String featureKey) {
        if ("common_feature_record".equals(tableName)) {
            sql.append(" WHERE feature_key = #{featureKey} AND deleted_at IS NULL");
        } else if ("audit_log".equals(tableName)) {
            sql.append(" WHERE audit_type = '").append(auditType(featureKey)).append("'");
        } else {
            sql.append(" WHERE deleted_at IS NULL");
        }
        if (params.get("q") != null && !params.get("q").toString().isBlank()) {
            if ("audit_log".equals(tableName)) {
                sql.append(" AND (lower(target_table) LIKE concat('%', lower(#{q}), '%') OR lower(target_key) LIKE concat('%', lower(#{q}), '%'))");
            } else {
                sql.append(" AND (lower(nameOrTitle) LIKE concat('%', lower(#{q}), '%') OR lower(business_id) LIKE concat('%', lower(#{q}), '%'))".replace("nameOrTitle", "common_feature_record".equals(tableName) ? "title" : "name"));
            }
        }
        if (params.get("from") != null && !params.get("from").toString().isBlank()) {
            sql.append(" AND ").append("audit_log".equals(tableName) ? "created_at" : "updated_at").append(" >= CAST(#{from} AS timestamp)");
        }
        if (params.get("to") != null && !params.get("to").toString().isBlank()) {
            sql.append(" AND ").append("audit_log".equals(tableName) ? "created_at" : "updated_at").append(" <= CAST(#{to} AS timestamp)");
        }
    }

    private static void appendCountWhere(StringBuilder sql, String tableName, String featureKey) {
        if ("common_feature_record".equals(tableName)) {
            sql.append(" WHERE feature_key = #{featureKey} AND deleted_at IS NULL");
        } else if ("audit_log".equals(tableName)) {
            sql.append(" WHERE audit_type = '").append(auditType(featureKey)).append("'");
        } else {
            sql.append(" WHERE deleted_at IS NULL");
        }
    }

    private static String auditType(String featureKey) {
        if ("permission-audit-logs".equals(featureKey)) return "PERMISSION";
        if ("privacy-access-logs".equals(featureKey) || "sensitive-access-logs".equals(featureKey)) return "PRIVACY";
        return AUDIT_FEATURES.contains(featureKey) ? "BUSINESS" : "BUSINESS";
    }

    private static String safeIdentifier(Object value) {
        String text = String.valueOf(value);
        if (!text.matches("[a-z_][a-z0-9_]*")) {
            throw new IllegalArgumentException("허용되지 않은 SQL 식별자입니다.");
        }
        return text;
    }
}
