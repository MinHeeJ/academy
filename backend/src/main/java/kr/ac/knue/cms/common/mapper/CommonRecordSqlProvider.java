package kr.ac.knue.cms.common.mapper;

import java.util.Map;

public class CommonRecordSqlProvider {
    public String select(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("""
                SELECT record_id, resource_type, business_key, title, status, effective_from, effective_to,
                       sort_order, payload::text AS payload, version_status, updated_at
                FROM common_records
                WHERE deleted = false AND resource_type = #{resourceType}
                """);
        if (has(params, "keyword")) {
            sql.append(" AND (title ILIKE '%' || #{keyword} || '%' OR business_key ILIKE '%' || #{keyword} || '%')");
        }
        if (has(params, "status")) {
            sql.append(" AND status = #{status}");
        }
        sql.append(" ORDER BY sort_order ASC, title ASC LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    public String count(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("""
                SELECT count(*)
                FROM common_records
                WHERE deleted = false AND resource_type = #{resourceType}
                """);
        if (has(params, "keyword")) {
            sql.append(" AND (title ILIKE '%' || #{keyword} || '%' OR business_key ILIKE '%' || #{keyword} || '%')");
        }
        if (has(params, "status")) {
            sql.append(" AND status = #{status}");
        }
        return sql.toString();
    }

    private boolean has(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value != null && !value.toString().isBlank();
    }
}
