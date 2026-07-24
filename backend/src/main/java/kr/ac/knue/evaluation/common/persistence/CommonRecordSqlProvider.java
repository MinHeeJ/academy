package kr.ac.knue.evaluation.common.persistence;

import java.util.Map;
import org.springframework.util.StringUtils;

public class CommonRecordSqlProvider {
    public String selectRecords(Map<String, Object> params) {
        String tableName = (String) params.get("tableName");
        StringBuilder sql = new StringBuilder("SELECT id, canonical_id, source_id, title, entity_name, business_key, display_order, status, use_yn, payload, created_at, updated_at FROM ");
        sql.append(tableName).append(" WHERE deleted_at IS NULL");
        if (StringUtils.hasText((String) params.get("filter"))) {
            sql.append(" AND (title ILIKE CONCAT('%', #{filter}, '%') OR business_key ILIKE CONCAT('%', #{filter}, '%') OR payload::text ILIKE CONCAT('%', #{filter}, '%'))");
        }
        sql.append(" ORDER BY display_order, id LIMIT #{limit} OFFSET #{offset}");
        return sql.toString();
    }

    public String countRecords(Map<String, Object> params) {
        String tableName = (String) params.get("tableName");
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ");
        sql.append(tableName).append(" WHERE deleted_at IS NULL");
        if (StringUtils.hasText((String) params.get("filter"))) {
            sql.append(" AND (title ILIKE CONCAT('%', #{filter}, '%') OR business_key ILIKE CONCAT('%', #{filter}, '%') OR payload::text ILIKE CONCAT('%', #{filter}, '%'))");
        }
        return sql.toString();
    }
}
