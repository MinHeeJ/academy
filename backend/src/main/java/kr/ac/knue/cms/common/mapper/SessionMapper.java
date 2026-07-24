package kr.ac.knue.cms.common.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

@Mapper
public interface SessionMapper {
    @Insert("INSERT INTO sessions (session_id, user_id, expires_at) VALUES (#{sessionId}, #{userId}, #{expiresAt})")
    void insert(@Param("sessionId") UUID sessionId, @Param("userId") UUID userId, @Param("expiresAt") OffsetDateTime expiresAt);
}
