package kr.ac.knue.cms.common.mapper;

import java.util.Map;

public class UserSqlProvider {
    public String select(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder(base());
        appendWhere(sql, params);
        sql.append(" ORDER BY u.employee_no ASC LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    public String count(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("SELECT count(*) FROM app_users u WHERE u.deleted = false");
        appendFilters(sql, params);
        return sql.toString();
    }

    private String base() {
        return """
                SELECT u.user_id, u.employee_no, u.login_id, u.full_name, u.department_name, u.position_name,
                       u.employment_status, u.system_enabled, u.retired_on, u.last_synced_at,
                       COALESCE(string_agg(ura.role_code, ',' ORDER BY ura.role_code) FILTER (WHERE ura.status = 'ACTIVE'), '') AS roles
                FROM app_users u
                LEFT JOIN user_role_assignments ura ON ura.user_id = u.user_id
                WHERE u.deleted = false
                """;
    }

    private void appendWhere(StringBuilder sql, Map<String, Object> params) {
        appendFilters(sql, params);
        sql.append("""
                 GROUP BY u.user_id, u.employee_no, u.login_id, u.full_name, u.department_name, u.position_name,
                          u.employment_status, u.system_enabled, u.retired_on, u.last_synced_at
                """);
    }

    private void appendFilters(StringBuilder sql, Map<String, Object> params) {
        if (has(params, "keyword")) {
            sql.append(" AND (u.employee_no ILIKE '%' || #{keyword} || '%' OR u.full_name ILIKE '%' || #{keyword} || '%' OR u.department_name ILIKE '%' || #{keyword} || '%')");
        }
        if (has(params, "systemEnabled")) {
            sql.append(" AND u.system_enabled = #{systemEnabled}");
        }
    }

    private boolean has(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value != null && !value.toString().isBlank();
    }
}
