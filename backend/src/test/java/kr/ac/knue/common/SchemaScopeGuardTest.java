package kr.ac.knue.common;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class SchemaScopeGuardTest {
    @Test
    void migrationContainsCommonFoundationTablesAndComments() throws Exception {
        String sql = new String(new ClassPathResource("db/migration/V001__common_foundation.sql").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        org.assertj.core.api.Assertions.assertThat(sql)
            .contains("CREATE TABLE IF NOT EXISTS user_account")
            .contains("CREATE TABLE IF NOT EXISTS audit_log")
            .contains("COMMENT ON TABLE batch_run")
            .contains("CREATE INDEX IF NOT EXISTS idx_batch_run_batch");
    }

    @Test
    void scopeGuardRejectsExcludedEvaluationBusinessTables() throws Exception {
        String sql = new String(new ClassPathResource("db/migration/V001__common_foundation.sql").getInputStream().readAllBytes(), StandardCharsets.UTF_8).toLowerCase();
        org.assertj.core.api.Assertions.assertThat(sql)
            .doesNotContain("evaluation_score")
            .doesNotContain("academic_support_application")
            .doesNotContain("achievement_input")
            .doesNotContain("evaluation_rule");
    }
}
