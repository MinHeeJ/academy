package kr.ac.knue.cms.common.web;

import kr.ac.knue.cms.common.mapper.HealthMapper;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class HealthService {
    private final HealthMapper healthMapper;
    private final Flyway flyway;

    public HealthService(HealthMapper healthMapper, Flyway flyway) {
        this.healthMapper = healthMapper;
        this.flyway = flyway;
    }

    public Map<String, Object> health() {
        Integer database = healthMapper.selectDatabasePing();
        MigrationInfo currentMigration = flyway.info().current();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("database", database != null && database == 1 ? "UP" : "DOWN");
        data.put("flywayVersion", currentMigration == null ? "none" : currentMigration.getVersion().getVersion());
        data.put("application", "cms-common");
        return data;
    }
}
