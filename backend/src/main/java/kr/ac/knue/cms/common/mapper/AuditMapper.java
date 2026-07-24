package kr.ac.knue.cms.common.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuditMapper {
    @Insert("""
            INSERT INTO audit_events (request_id, actor_login_id, action, target_type, target_id, result, detail)
            VALUES (#{requestId}, #{actor}, #{action}, #{targetType}, #{targetId}, #{result}, CAST(#{detail} AS jsonb))
            """)
    void insert(@Param("requestId") String requestId,
                @Param("actor") String actor,
                @Param("action") String action,
                @Param("targetType") String targetType,
                @Param("targetId") String targetId,
                @Param("result") String result,
                @Param("detail") String detail);
}
