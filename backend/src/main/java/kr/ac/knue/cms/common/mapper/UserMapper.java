package kr.ac.knue.cms.common.mapper;

import kr.ac.knue.cms.common.domain.RoleRow;
import kr.ac.knue.cms.common.domain.UserRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface UserMapper {
    @SelectProvider(type = UserSqlProvider.class, method = "select")
    List<UserRow> select(Map<String, Object> params);

    @SelectProvider(type = UserSqlProvider.class, method = "count")
    long count(Map<String, Object> params);

    @Select("SELECT role_code, role_name, purpose, default_scope, grant_policy FROM roles ORDER BY role_code")
    List<RoleRow> roles();

    @Select("""
            SELECT u.user_id, u.employee_no, u.login_id, u.full_name, u.department_name, u.position_name,
                   u.employment_status, u.system_enabled, u.retired_on, u.last_synced_at,
                   COALESCE(string_agg(ura.role_code, ',' ORDER BY ura.role_code) FILTER (WHERE ura.status = 'ACTIVE'), '') AS roles
            FROM app_users u
            LEFT JOIN user_role_assignments ura ON ura.user_id = u.user_id
            WHERE u.login_id = #{loginId} AND u.deleted = false
            GROUP BY u.user_id, u.employee_no, u.login_id, u.full_name, u.department_name, u.position_name,
                     u.employment_status, u.system_enabled, u.retired_on, u.last_synced_at
            """)
    Optional<UserRow> findByLoginId(@Param("loginId") String loginId);

    @Update("UPDATE app_users SET system_enabled = #{enabled}, updated_at = now(), updated_by = #{actor} WHERE user_id = #{userId} AND deleted = false")
    int updateSystemUse(@Param("userId") UUID userId, @Param("enabled") boolean enabled, @Param("actor") String actor);

    @Update("""
            UPDATE roles
            SET role_name = COALESCE(NULLIF(#{roleName}, ''), role_name),
                purpose = COALESCE(NULLIF(#{purpose}, ''), purpose),
                default_scope = COALESCE(NULLIF(#{defaultScope}, ''), default_scope),
                grant_policy = COALESCE(NULLIF(#{grantPolicy}, ''), grant_policy),
                updated_at = now()
            WHERE role_code = #{roleCode}
            """)
    int updateRole(@Param("roleCode") String roleCode,
                   @Param("roleName") String roleName,
                   @Param("purpose") String purpose,
                   @Param("defaultScope") String defaultScope,
                   @Param("grantPolicy") String grantPolicy);
}
