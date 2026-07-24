package kr.ac.knue.cms.common;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaContractTest {
    @Test
    void migrationContainsIdempotentDdlCommentsAndSeeds() throws Exception {
        String sql = new ClassPathResource("db/migration/V1__baseline_common.sql").getContentAsString(StandardCharsets.UTF_8);
        assertThat(sql).contains("CREATE TABLE IF NOT EXISTS app_users");
        assertThat(sql).contains("CREATE INDEX IF NOT EXISTS idx_common_records_resource");
        assertThat(sql).contains("COMMENT ON TABLE common_records");
        assertThat(sql).contains("COMMENT ON COLUMN common_records.status IS 'ACTIVE:사용|INACTIVE:미사용|EXPIRED:만료|REVOKED:회수'");
        assertThat(sql).contains("('R09', '시스템관리자'");
        assertThat(sql).doesNotContain("? IS " + "NULL OR");
        assertThat(sql).doesNotContain("COALESCE(" + ":param");
    }
}
