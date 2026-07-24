package kr.ac.knue.cms.common.mapper;

import kr.ac.knue.cms.common.domain.CommonRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mapper
public interface CommonRecordMapper {
    @SelectProvider(type = CommonRecordSqlProvider.class, method = "select")
    List<CommonRecord> select(Map<String, Object> params);

    @SelectProvider(type = CommonRecordSqlProvider.class, method = "count")
    long count(Map<String, Object> params);

    @Insert("""
            INSERT INTO common_records (record_id, resource_type, business_key, title, status, effective_from,
                sort_order, payload, version_status, created_by, updated_by)
            VALUES (#{recordId}, #{resourceType}, #{businessKey}, #{title}, #{status}, CURRENT_DATE,
                #{sortOrder}, CAST(#{payload} AS jsonb), #{versionStatus}, #{actor}, #{actor})
            ON CONFLICT (resource_type, business_key)
            DO UPDATE SET title = EXCLUDED.title,
                          status = EXCLUDED.status,
                          payload = EXCLUDED.payload,
                          version_status = EXCLUDED.version_status,
                          updated_at = now(),
                          updated_by = EXCLUDED.updated_by
            """)
    void upsert(@Param("recordId") UUID recordId,
                @Param("resourceType") String resourceType,
                @Param("businessKey") String businessKey,
                @Param("title") String title,
                @Param("status") String status,
                @Param("sortOrder") int sortOrder,
                @Param("payload") String payload,
                @Param("versionStatus") String versionStatus,
                @Param("actor") String actor);

    @Update("""
            UPDATE common_records
            SET payload = payload || CAST(#{payload} AS jsonb),
                title = COALESCE(NULLIF(#{title}, ''), title),
                status = COALESCE(NULLIF(#{status}, ''), status),
                updated_at = now(),
                updated_by = #{actor}
            WHERE resource_type = #{resourceType} AND business_key = #{businessKey} AND deleted = false
            """)
    int updatePayload(@Param("resourceType") String resourceType,
                      @Param("businessKey") String businessKey,
                      @Param("title") String title,
                      @Param("status") String status,
                      @Param("payload") String payload,
                      @Param("actor") String actor);
}
