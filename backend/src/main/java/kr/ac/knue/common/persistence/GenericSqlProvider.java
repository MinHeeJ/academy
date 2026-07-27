package kr.ac.knue.common.persistence;

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class GenericSqlProvider {
    public String selectPage(Map<String, Object> params) {
        String table = (String) params.get("table");
        @SuppressWarnings("unchecked") List<String> columns = (List<String>) params.get("columns");
        @SuppressWarnings("unchecked") List<String> searchColumns = (List<String>) params.get("searchColumns");
        String keyword = (String) params.get("keyword");
        StringBuilder sql = new StringBuilder("SELECT ").append(String.join(", ", columns)).append(" FROM ").append(table).append(" WHERE 1=1");
        if (keyword != null && !keyword.isBlank() && !searchColumns.isEmpty()) {
            StringJoiner joiner = new StringJoiner(" OR ", " AND (", ")");
            for (String column : searchColumns) {
                joiner.add("LOWER(CAST(" + column + " AS TEXT)) LIKE LOWER(CONCAT('%', #{keyword}, '%'))");
            }
            sql.append(joiner);
        }
        if (columns.contains("active")) {
            sql.append(" AND active = true");
        }
        if (columns.contains("status") && table.equals("attachment_file")) {
            sql.append(" AND status <> 'DELETED'");
        }
        sql.append(" ORDER BY ").append(columns.get(0)).append(" LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    public String countRows(Map<String, Object> params) {
        String table = (String) params.get("table");
        @SuppressWarnings("unchecked") List<String> searchColumns = (List<String>) params.get("searchColumns");
        String keyword = (String) params.get("keyword");
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ").append(table).append(" WHERE 1=1");
        if (keyword != null && !keyword.isBlank() && !searchColumns.isEmpty()) {
            StringJoiner joiner = new StringJoiner(" OR ", " AND (", ")");
            for (String column : searchColumns) {
                joiner.add("LOWER(CAST(" + column + " AS TEXT)) LIKE LOWER(CONCAT('%', #{keyword}, '%'))");
            }
            sql.append(joiner);
        }
        return sql.toString();
    }
}
