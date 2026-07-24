-- schema.sql: PostgreSQL 16 idempotent baseline for common foundation
CREATE TABLE IF NOT EXISTS user_account (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT user_account_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE user_account IS 'KORUS 원천 사용자 snapshot과 분리하여 내부 시스템 사용여부와 업무 역할 매핑 상태를 관리하는 사용자 계정 테이블.';
COMMENT ON COLUMN user_account.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN user_account.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN user_account.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN user_account.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_user_account_canonical ON user_account (canonical_id);
CREATE INDEX IF NOT EXISTS idx_user_account_business_key ON user_account (business_key);
CREATE INDEX IF NOT EXISTS idx_user_account_payload_gin ON user_account USING GIN (payload);
CREATE TABLE IF NOT EXISTS organization (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT organization_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE organization IS '대학·대학원·단과대학·학과·부서의 계층과 적용기간 이력을 조회하기 위한 조직 테이블.';
COMMENT ON COLUMN organization.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN organization.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN organization.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN organization.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_organization_canonical ON organization (canonical_id);
CREATE INDEX IF NOT EXISTS idx_organization_business_key ON organization (business_key);
CREATE INDEX IF NOT EXISTS idx_organization_payload_gin ON organization USING GIN (payload);
CREATE TABLE IF NOT EXISTS position_assignment (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT position_assignment_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE position_assignment IS '학과장 등 보직을 사용자·조직·유효기간 기준으로 관리하는 보직 배정 테이블.';
COMMENT ON COLUMN position_assignment.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN position_assignment.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN position_assignment.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN position_assignment.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_position_assignment_canonical ON position_assignment (canonical_id);
CREATE INDEX IF NOT EXISTS idx_position_assignment_business_key ON position_assignment (business_key);
CREATE INDEX IF NOT EXISTS idx_position_assignment_payload_gin ON position_assignment USING GIN (payload);
CREATE TABLE IF NOT EXISTS business_assignment (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT business_assignment_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE business_assignment IS '업무조직별 담당자와 담당 업무영역, 지정기간에 따른 데이터 범위를 관리하는 업무담당자 테이블.';
COMMENT ON COLUMN business_assignment.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN business_assignment.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN business_assignment.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN business_assignment.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_business_assignment_canonical ON business_assignment (canonical_id);
CREATE INDEX IF NOT EXISTS idx_business_assignment_business_key ON business_assignment (business_key);
CREATE INDEX IF NOT EXISTS idx_business_assignment_payload_gin ON business_assignment USING GIN (payload);
CREATE TABLE IF NOT EXISTS role (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT role_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE role IS 'R01~R09 역할의 목적, 부여 기준, 기본 데이터 범위를 보존하는 역할 테이블.';
COMMENT ON COLUMN role.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN role.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN role.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN role.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_role_canonical ON role (canonical_id);
CREATE INDEX IF NOT EXISTS idx_role_business_key ON role (business_key);
CREATE INDEX IF NOT EXISTS idx_role_payload_gin ON role USING GIN (payload);
CREATE TABLE IF NOT EXISTS user_role_assignment (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT user_role_assignment_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE user_role_assignment IS '사용자에게 부여된 수동 또는 보직 기반 역할과 유효기간·승인자를 기록하는 사용자 역할 테이블.';
COMMENT ON COLUMN user_role_assignment.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN user_role_assignment.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN user_role_assignment.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN user_role_assignment.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_user_role_assignment_canonical ON user_role_assignment (canonical_id);
CREATE INDEX IF NOT EXISTS idx_user_role_assignment_business_key ON user_role_assignment (business_key);
CREATE INDEX IF NOT EXISTS idx_user_role_assignment_payload_gin ON user_role_assignment USING GIN (payload);
CREATE TABLE IF NOT EXISTS menu_permission (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT menu_permission_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE menu_permission IS '역할·조직·사용자별 메뉴 접근 허용 여부를 화면 노출과 서버 접근통제에 적용하는 메뉴 권한 테이블.';
COMMENT ON COLUMN menu_permission.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN menu_permission.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu_permission.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu_permission.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_menu_permission_canonical ON menu_permission (canonical_id);
CREATE INDEX IF NOT EXISTS idx_menu_permission_business_key ON menu_permission (business_key);
CREATE INDEX IF NOT EXISTS idx_menu_permission_payload_gin ON menu_permission USING GIN (payload);
CREATE TABLE IF NOT EXISTS function_permission (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT function_permission_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE function_permission IS '화면별 조회·등록·수정·삭제·승인·Excel·일괄처리 기능 권한을 역할별로 관리하는 기능 권한 테이블.';
COMMENT ON COLUMN function_permission.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN function_permission.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN function_permission.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN function_permission.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_function_permission_canonical ON function_permission (canonical_id);
CREATE INDEX IF NOT EXISTS idx_function_permission_business_key ON function_permission (business_key);
CREATE INDEX IF NOT EXISTS idx_function_permission_payload_gin ON function_permission USING GIN (payload);
CREATE TABLE IF NOT EXISTS data_scope_permission (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT data_scope_permission_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE data_scope_permission IS '역할별 SELF/DEPARTMENT/COLLEGE/BUSINESS_AREA/ALL 데이터 범위를 서버 조회조건에 적용하기 위한 테이블.';
COMMENT ON COLUMN data_scope_permission.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN data_scope_permission.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN data_scope_permission.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN data_scope_permission.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_data_scope_permission_canonical ON data_scope_permission (canonical_id);
CREATE INDEX IF NOT EXISTS idx_data_scope_permission_business_key ON data_scope_permission (business_key);
CREATE INDEX IF NOT EXISTS idx_data_scope_permission_payload_gin ON data_scope_permission USING GIN (payload);
CREATE TABLE IF NOT EXISTS period_permission (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT period_permission_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE period_permission IS '업무 기간과 기능 권한을 연결하여 시작·종료 일시에 따른 활성 상태를 관리하는 기간별 권한 테이블.';
COMMENT ON COLUMN period_permission.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN period_permission.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN period_permission.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN period_permission.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_period_permission_canonical ON period_permission (canonical_id);
CREATE INDEX IF NOT EXISTS idx_period_permission_business_key ON period_permission (business_key);
CREATE INDEX IF NOT EXISTS idx_period_permission_payload_gin ON period_permission USING GIN (payload);
CREATE TABLE IF NOT EXISTS temporary_permission (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT temporary_permission_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE temporary_permission IS '특정 교원·업무자료에 대한 제한기간 임시 권한과 자동 회수 상태를 관리하는 테이블.';
COMMENT ON COLUMN temporary_permission.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN temporary_permission.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN temporary_permission.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN temporary_permission.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_temporary_permission_canonical ON temporary_permission (canonical_id);
CREATE INDEX IF NOT EXISTS idx_temporary_permission_business_key ON temporary_permission (business_key);
CREATE INDEX IF NOT EXISTS idx_temporary_permission_payload_gin ON temporary_permission USING GIN (payload);
CREATE TABLE IF NOT EXISTS authorization_change_log (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT authorization_change_log_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE authorization_change_log IS '권한 변경 전후 값, 처리자, 대상자, 사유, 요청 식별자를 보존하는 권한 변경 이력 테이블.';
COMMENT ON COLUMN authorization_change_log.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN authorization_change_log.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN authorization_change_log.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN authorization_change_log.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_authorization_change_log_canonical ON authorization_change_log (canonical_id);
CREATE INDEX IF NOT EXISTS idx_authorization_change_log_business_key ON authorization_change_log (business_key);
CREATE INDEX IF NOT EXISTS idx_authorization_change_log_payload_gin ON authorization_change_log USING GIN (payload);
CREATE TABLE IF NOT EXISTS menu (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT menu_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE menu IS '메뉴 트리와 화면 연결 정보를 함께 보존하여 메뉴 구조/정보 조회에 사용하는 메뉴 테이블.';
COMMENT ON COLUMN menu.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN menu.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_menu_canonical ON menu (canonical_id);
CREATE INDEX IF NOT EXISTS idx_menu_business_key ON menu (business_key);
CREATE INDEX IF NOT EXISTS idx_menu_payload_gin ON menu USING GIN (payload);
CREATE TABLE IF NOT EXISTS menu_usage (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT menu_usage_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE menu_usage IS '메뉴 사용여부와 노출기간, 직접 URL 차단 상태를 관리하는 메뉴 사용 테이블.';
COMMENT ON COLUMN menu_usage.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN menu_usage.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu_usage.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN menu_usage.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_menu_usage_canonical ON menu_usage (canonical_id);
CREATE INDEX IF NOT EXISTS idx_menu_usage_business_key ON menu_usage (business_key);
CREATE INDEX IF NOT EXISTS idx_menu_usage_payload_gin ON menu_usage USING GIN (payload);
CREATE TABLE IF NOT EXISTS code_group (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT code_group_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE code_group IS '공통코드 그룹의 식별자, 명칭, 설명, 관리부서를 관리하는 코드그룹 테이블.';
COMMENT ON COLUMN code_group.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN code_group.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_group.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_group.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_code_group_canonical ON code_group (canonical_id);
CREATE INDEX IF NOT EXISTS idx_code_group_business_key ON code_group (business_key);
CREATE INDEX IF NOT EXISTS idx_code_group_payload_gin ON code_group USING GIN (payload);
CREATE TABLE IF NOT EXISTS code_detail (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT code_detail_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE code_detail IS '상세코드 값, 코드명, 유효기간, 사용여부를 관리하며 삭제 대신 사용중지 정책을 적용하는 상세코드 테이블.';
COMMENT ON COLUMN code_detail.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN code_detail.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_detail.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_detail.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_code_detail_canonical ON code_detail (canonical_id);
CREATE INDEX IF NOT EXISTS idx_code_detail_business_key ON code_detail (business_key);
CREATE INDEX IF NOT EXISTS idx_code_detail_payload_gin ON code_detail USING GIN (payload);
CREATE TABLE IF NOT EXISTS system_setting (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT system_setting_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE system_setting IS '세션 유휴시간, 페이지 크기, 검색기간 등 공통 환경설정 값을 관리하는 시스템 설정 테이블.';
COMMENT ON COLUMN system_setting.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN system_setting.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN system_setting.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN system_setting.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_system_setting_canonical ON system_setting (canonical_id);
CREATE INDEX IF NOT EXISTS idx_system_setting_business_key ON system_setting (business_key);
CREATE INDEX IF NOT EXISTS idx_system_setting_payload_gin ON system_setting USING GIN (payload);
CREATE TABLE IF NOT EXISTS base_year (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT base_year_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE base_year IS '현재 평가연도와 기본 조회연도, 연도별 기준정보 복사·초기화 정책을 관리하는 기준연도 테이블.';
COMMENT ON COLUMN base_year.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN base_year.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN base_year.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN base_year.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_base_year_canonical ON base_year (canonical_id);
CREATE INDEX IF NOT EXISTS idx_base_year_business_key ON base_year (business_key);
CREATE INDEX IF NOT EXISTS idx_base_year_payload_gin ON base_year USING GIN (payload);
CREATE TABLE IF NOT EXISTS file_policy (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT file_policy_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE file_policy IS '업무별 허용 확장자, 용량, 개수, 악성검사 여부를 관리하는 파일 정책 테이블.';
COMMENT ON COLUMN file_policy.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN file_policy.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN file_policy.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN file_policy.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_file_policy_canonical ON file_policy (canonical_id);
CREATE INDEX IF NOT EXISTS idx_file_policy_business_key ON file_policy (business_key);
CREATE INDEX IF NOT EXISTS idx_file_policy_payload_gin ON file_policy USING GIN (payload);
CREATE TABLE IF NOT EXISTS message_template (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT message_template_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE message_template IS '저장·삭제·오류·세션만료 등 공통 메시지 코드와 사용자 문구를 관리하는 메시지 템플릿 테이블.';
COMMENT ON COLUMN message_template.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN message_template.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN message_template.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN message_template.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_message_template_canonical ON message_template (canonical_id);
CREATE INDEX IF NOT EXISTS idx_message_template_business_key ON message_template (business_key);
CREATE INDEX IF NOT EXISTS idx_message_template_payload_gin ON message_template USING GIN (payload);
CREATE TABLE IF NOT EXISTS notice (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT notice_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE notice IS '공지 제목, 게시기간, 대상 역할·조직, 중요여부, 첨부 상태를 관리하는 공지사항 테이블.';
COMMENT ON COLUMN notice.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN notice.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN notice.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN notice.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_notice_canonical ON notice (canonical_id);
CREATE INDEX IF NOT EXISTS idx_notice_business_key ON notice (business_key);
CREATE INDEX IF NOT EXISTS idx_notice_payload_gin ON notice USING GIN (payload);
CREATE TABLE IF NOT EXISTS help_topic (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT help_topic_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE help_topic IS '화면ID별 업무 설명, 입력 기준, FAQ, 연락처를 관리하는 도움말 테이블.';
COMMENT ON COLUMN help_topic.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN help_topic.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN help_topic.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN help_topic.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_help_topic_canonical ON help_topic (canonical_id);
CREATE INDEX IF NOT EXISTS idx_help_topic_business_key ON help_topic (business_key);
CREATE INDEX IF NOT EXISTS idx_help_topic_payload_gin ON help_topic USING GIN (payload);
CREATE TABLE IF NOT EXISTS manual_version (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT manual_version_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE manual_version IS '사용자·관리자 매뉴얼의 버전, 대상 역할, 시행일, 파일 원본명을 관리하는 매뉴얼 버전 테이블.';
COMMENT ON COLUMN manual_version.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN manual_version.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN manual_version.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN manual_version.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_manual_version_canonical ON manual_version (canonical_id);
CREATE INDEX IF NOT EXISTS idx_manual_version_business_key ON manual_version (business_key);
CREATE INDEX IF NOT EXISTS idx_manual_version_payload_gin ON manual_version USING GIN (payload);
CREATE TABLE IF NOT EXISTS permission_decision (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT permission_decision_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE permission_decision IS '현재 사용자 역할별 접근 가능 메뉴, 기능권한, 데이터범위 판정 결과를 보존하는 권한 결정 테이블.';
COMMENT ON COLUMN permission_decision.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN permission_decision.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN permission_decision.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN permission_decision.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_permission_decision_canonical ON permission_decision (canonical_id);
CREATE INDEX IF NOT EXISTS idx_permission_decision_business_key ON permission_decision (business_key);
CREATE INDEX IF NOT EXISTS idx_permission_decision_payload_gin ON permission_decision USING GIN (payload);
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT audit_log_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE audit_log IS '개인정보·중요정보 조회와 등록·수정·삭제 변경 전후 맥락을 보존하는 감사 로그 테이블.';
COMMENT ON COLUMN audit_log.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN audit_log.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN audit_log.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN audit_log.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_audit_log_canonical ON audit_log (canonical_id);
CREATE INDEX IF NOT EXISTS idx_audit_log_business_key ON audit_log (business_key);
CREATE INDEX IF NOT EXISTS idx_audit_log_payload_gin ON audit_log USING GIN (payload);
CREATE TABLE IF NOT EXISTS ui_state_rule (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ui_state_rule_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE ui_state_rule IS 'loading/empty/error/permission-denied/success 화면 상태 표준 문구와 CTA를 관리하는 UI 상태 규칙 테이블.';
COMMENT ON COLUMN ui_state_rule.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN ui_state_rule.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN ui_state_rule.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN ui_state_rule.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_ui_state_rule_canonical ON ui_state_rule (canonical_id);
CREATE INDEX IF NOT EXISTS idx_ui_state_rule_business_key ON ui_state_rule (business_key);
CREATE INDEX IF NOT EXISTS idx_ui_state_rule_payload_gin ON ui_state_rule USING GIN (payload);
CREATE TABLE IF NOT EXISTS excel_upload_job (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT excel_upload_job_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE excel_upload_job IS 'Excel 업로드 검증 결과, 오류 행, 반영 가능 여부를 기록하는 업로드 Job 테이블.';
COMMENT ON COLUMN excel_upload_job.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN excel_upload_job.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN excel_upload_job.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN excel_upload_job.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_excel_upload_job_canonical ON excel_upload_job (canonical_id);
CREATE INDEX IF NOT EXISTS idx_excel_upload_job_business_key ON excel_upload_job (business_key);
CREATE INDEX IF NOT EXISTS idx_excel_upload_job_payload_gin ON excel_upload_job USING GIN (payload);
CREATE TABLE IF NOT EXISTS file_attachment (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT file_attachment_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE file_attachment IS '첨부파일 원본명, 크기, 검사상태, 논리삭제 상태를 관리하되 저장경로는 외부에 노출하지 않는 테이블.';
COMMENT ON COLUMN file_attachment.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN file_attachment.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN file_attachment.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN file_attachment.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_file_attachment_canonical ON file_attachment (canonical_id);
CREATE INDEX IF NOT EXISTS idx_file_attachment_business_key ON file_attachment (business_key);
CREATE INDEX IF NOT EXISTS idx_file_attachment_payload_gin ON file_attachment USING GIN (payload);
CREATE TABLE IF NOT EXISTS request_trace (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT request_trace_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE request_trace IS 'X-Request-Id 기준으로 API·검증·배치 처리 흐름과 오류 상태를 추적하는 요청 추적 테이블.';
COMMENT ON COLUMN request_trace.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN request_trace.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN request_trace.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN request_trace.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_request_trace_canonical ON request_trace (canonical_id);
CREATE INDEX IF NOT EXISTS idx_request_trace_business_key ON request_trace (business_key);
CREATE INDEX IF NOT EXISTS idx_request_trace_payload_gin ON request_trace USING GIN (payload);
CREATE TABLE IF NOT EXISTS quality_gate_result (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT quality_gate_result_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE quality_gate_result IS '접근성, 데이터 표준, 시큐어코딩, 성능, 요구사항 테스트 판정 증거를 저장하는 품질 게이트 테이블.';
COMMENT ON COLUMN quality_gate_result.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN quality_gate_result.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN quality_gate_result.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN quality_gate_result.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_quality_gate_result_canonical ON quality_gate_result (canonical_id);
CREATE INDEX IF NOT EXISTS idx_quality_gate_result_business_key ON quality_gate_result (business_key);
CREATE INDEX IF NOT EXISTS idx_quality_gate_result_payload_gin ON quality_gate_result USING GIN (payload);
CREATE TABLE IF NOT EXISTS batch_job (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT batch_job_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE batch_job IS '배치 정의·실행 이력·재처리 metadata만 관리하고 평가자료 생성·점수산출 로직은 포함하지 않는 테이블.';
COMMENT ON COLUMN batch_job.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN batch_job.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN batch_job.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN batch_job.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_batch_job_canonical ON batch_job (canonical_id);
CREATE INDEX IF NOT EXISTS idx_batch_job_business_key ON batch_job (business_key);
CREATE INDEX IF NOT EXISTS idx_batch_job_payload_gin ON batch_job USING GIN (payload);
CREATE TABLE IF NOT EXISTS korus_user_snapshot (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT korus_user_snapshot_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE korus_user_snapshot IS 'KORUS 원천 인사·조직·보직 정보를 조회 전용 Mock snapshot으로 제공하는 테이블.';
COMMENT ON COLUMN korus_user_snapshot.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN korus_user_snapshot.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN korus_user_snapshot.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN korus_user_snapshot.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_korus_user_snapshot_canonical ON korus_user_snapshot (canonical_id);
CREATE INDEX IF NOT EXISTS idx_korus_user_snapshot_business_key ON korus_user_snapshot (business_key);
CREATE INDEX IF NOT EXISTS idx_korus_user_snapshot_payload_gin ON korus_user_snapshot USING GIN (payload);
CREATE TABLE IF NOT EXISTS health_status (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT health_status_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE health_status IS '기술스택과 backend/database 상태를 health endpoint에서 조회하기 위한 상태 테이블.';
COMMENT ON COLUMN health_status.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN health_status.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN health_status.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN health_status.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_health_status_canonical ON health_status (canonical_id);
CREATE INDEX IF NOT EXISTS idx_health_status_business_key ON health_status (business_key);
CREATE INDEX IF NOT EXISTS idx_health_status_payload_gin ON health_status USING GIN (payload);
CREATE TABLE IF NOT EXISTS ui_reference_contract (
    id BIGSERIAL PRIMARY KEY,
    canonical_id VARCHAR(16) NOT NULL,
    source_id VARCHAR(32),
    title VARCHAR(200) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    business_key VARCHAR(160) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    use_yn BOOLEAN NOT NULL DEFAULT TRUE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ui_reference_contract_business_key_unique UNIQUE (business_key)
);

COMMENT ON TABLE ui_reference_contract IS 'meta.discourse.org 레퍼런스의 sidebar/header/card/table density/color token/responsive 규칙을 보존하는 UI 계약 테이블.';
COMMENT ON COLUMN ui_reference_contract.status IS 'ACTIVE:활성|INACTIVE:비활성|PENDING:대기|VALIDATING:검증중|RUNNING:실행중|SUCCESS:성공|FAILED:실패|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN ui_reference_contract.created_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN ui_reference_contract.updated_by IS 'user_account.id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN ui_reference_contract.payload IS 'CommonCatalogService 또는 해당 업무 서비스가 조회/변경 시 애플리케이션에서 갱신하는 JSONB 확장 필드';
CREATE INDEX IF NOT EXISTS idx_ui_reference_contract_canonical ON ui_reference_contract (canonical_id);
CREATE INDEX IF NOT EXISTS idx_ui_reference_contract_business_key ON ui_reference_contract (business_key);
CREATE INDEX IF NOT EXISTS idx_ui_reference_contract_payload_gin ON ui_reference_contract USING GIN (payload);
INSERT INTO user_account (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-001', 'CMN-FR-001', '사용자 관리', 'user_account', 'REQ-001-001', 1, 'ACTIVE', '{"route": "/admin/users", "apiPath": "/api/admin/users", "operationId": "listUsers", "menuGroup": "사용자·조직 관리", "columns": ["교번", "성명", "소속", "직급", "재직상태", "역할", "동기화일"], "searchFields": ["교번", "성명", "소속", "직급", "재직상태", "역할", "사용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false, "교번": "20081234", "성명": "김교수", "소속": "컴퓨터교육과", "직급": "교수", "재직상태": "재직", "역할": "R01,R03", "동기화일": "2026-07-24"}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO organization (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-002', 'CMN-FR-002', '조직 관리', 'organization', 'REQ-002-002', 2, 'ACTIVE', '{"route": "/admin/organizations", "apiPath": "/api/admin/organizations", "operationId": "listOrganizations", "menuGroup": "사용자·조직 관리", "columns": ["조직코드", "조직명", "상위조직", "적용기간", "사용"], "searchFields": ["조직코드", "조직명", "상위조직", "적용일", "사용상태"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO position_assignment (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-003', 'CMN-FR-003', '보직 관리', 'position_assignment', 'REQ-003-003', 3, 'ACTIVE', '{"route": "/admin/positions", "apiPath": "/api/admin/positions", "operationId": "listPositions", "menuGroup": "사용자·조직 관리", "columns": ["보직명", "교번", "성명", "조직", "기간", "역할연계"], "searchFields": ["보직코드", "사용자", "조직", "유효기간", "활성여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO business_assignment (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-004', 'CMN-FR-004', '업무담당자 관리', 'business_assignment', 'REQ-004-004', 4, 'ACTIVE', '{"route": "/admin/business-assignments", "apiPath": "/api/admin/business-assignments", "operationId": "listBusinessAssignments", "menuGroup": "사용자·조직 관리", "columns": ["담당자", "업무영역", "데이터범위", "시작일", "종료일", "처리권한"], "searchFields": ["담당자", "조직", "업무영역", "기간", "활성여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO role (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-005', 'CMN-FR-005', '역할 관리', 'role', 'REQ-005-005', 5, 'ACTIVE', '{"route": "/admin/roles", "apiPath": "/api/admin/roles", "operationId": "listRoles", "menuGroup": "역할·권한 관리", "columns": ["역할코드", "역할명", "목적", "부여기준", "기본범위", "사용자수"], "searchFields": ["역할코드", "역할명", "데이터범위", "사용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO user_role_assignment (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-006', 'CMN-FR-006', '사용자 역할 관리', 'user_role_assignment', 'REQ-006-006', 6, 'ACTIVE', '{"route": "/admin/user-roles", "apiPath": "/api/admin/user-roles", "operationId": "listUserRoles", "menuGroup": "역할·권한 관리", "columns": ["사용자", "역할", "부여유형", "승인자", "기간"], "searchFields": ["사용자", "역할", "부여유형", "유효기간", "승인자"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO menu_permission (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-007', 'CMN-FR-007', '메뉴 권한 관리', 'menu_permission', 'REQ-007-007', 7, 'ACTIVE', '{"route": "/admin/menu-permissions", "apiPath": "/api/admin/menu-permissions", "operationId": "listMenuPermissions", "menuGroup": "역할·권한 관리", "columns": ["메뉴명", "주체", "접근여부", "적용기간", "서버통제"], "searchFields": ["주체유형", "역할", "메뉴", "허용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO function_permission (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-008', 'CMN-FR-008', '기능 권한 관리', 'function_permission', 'REQ-008-008', 8, 'ACTIVE', '{"route": "/admin/function-permissions", "apiPath": "/api/admin/function-permissions", "operationId": "listFunctionPermissions", "menuGroup": "역할·권한 관리", "columns": ["화면ID", "역할", "기능", "허용여부", "기간조건"], "searchFields": ["역할", "화면ID", "기능", "허용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO data_scope_permission (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-009', 'CMN-FR-009', '데이터 범위 권한', 'data_scope_permission', 'REQ-009-009', 9, 'ACTIVE', '{"route": "/admin/data-scope-permissions", "apiPath": "/api/admin/data-scope-permissions", "operationId": "listDataScopePermissions", "menuGroup": "역할·권한 관리", "columns": ["역할", "범위", "조직조건", "업무영역", "설명"], "searchFields": ["역할", "사용자", "조직", "범위"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO period_permission (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-010', 'CMN-FR-010', '기간별 권한 관리', 'period_permission', 'REQ-010-010', 10, 'ACTIVE', '{"route": "/admin/period-permissions", "apiPath": "/api/admin/period-permissions", "operationId": "listPeriodPermissions", "menuGroup": "역할·권한 관리", "columns": ["기능명", "시작일", "종료일", "상태", "연결권한"], "searchFields": ["기능", "시작일", "종료일", "활성여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO temporary_permission (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-011', 'CMN-FR-011', '임시 권한 관리', 'temporary_permission', 'REQ-011-011', 11, 'ACTIVE', '{"route": "/admin/temporary-permissions", "apiPath": "/api/admin/temporary-permissions", "operationId": "listTemporaryPermissions", "menuGroup": "역할·권한 관리", "columns": ["대상자", "자료ID", "권한", "만료일", "상태", "사유"], "searchFields": ["대상자", "자료ID", "권한유형", "만료여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO authorization_change_log (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-012', 'CMN-FR-012', '권한 변경 이력', 'authorization_change_log', 'REQ-012-012', 12, 'ACTIVE', '{"route": "/admin/authorization-change-logs", "apiPath": "/api/admin/authorization-change-logs", "operationId": "listAuthorizationChangeLogs", "menuGroup": "역할·권한 관리", "columns": ["처리자", "대상", "변경유형", "Before", "After", "요청ID"], "searchFields": ["대상자", "처리자", "권한유형", "기간", "사유"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO menu (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-013', 'CMN-FR-013', '메뉴 구조 관리', 'menu', 'REQ-013-013', 13, 'ACTIVE', '{"route": "/admin/menu-tree", "apiPath": "/api/admin/menu-tree", "operationId": "listMenuTree", "menuGroup": "메뉴·코드 관리", "columns": ["메뉴명", "상위메뉴", "계층", "표시순서", "하위수"], "searchFields": ["메뉴명", "계층", "사용상태"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO menu (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-014', 'CMN-FR-014', '메뉴 정보 관리', 'menu', 'REQ-014-014', 14, 'ACTIVE', '{"route": "/admin/menus", "apiPath": "/api/admin/menus", "operationId": "listMenus", "menuGroup": "메뉴·코드 관리", "columns": ["메뉴명", "화면ID", "URL", "아이콘", "설명"], "searchFields": ["화면ID", "URL", "업무구분"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO menu_usage (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-015', 'CMN-FR-015', '메뉴 사용 관리', 'menu_usage', 'REQ-015-015', 15, 'ACTIVE', '{"route": "/admin/menu-usage", "apiPath": "/api/admin/menu-usage", "operationId": "listMenuUsage", "menuGroup": "메뉴·코드 관리", "columns": ["메뉴", "사용여부", "노출시작", "노출종료", "직접접근"], "searchFields": ["메뉴명", "사용여부", "노출기간"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO code_group (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-016', 'CMN-FR-016', '코드그룹 관리', 'code_group', 'REQ-016-016', 16, 'ACTIVE', '{"route": "/admin/code-groups", "apiPath": "/api/admin/code-groups", "operationId": "listCodeGroups", "menuGroup": "메뉴·코드 관리", "columns": ["그룹ID", "명칭", "설명", "관리부서", "상세코드수"], "searchFields": ["그룹ID", "그룹명", "사용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO code_detail (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-017', 'CMN-FR-017', '상세코드 관리', 'code_detail', 'REQ-017-017', 17, 'ACTIVE', '{"route": "/admin/codes", "apiPath": "/api/admin/codes", "operationId": "listCodes", "menuGroup": "메뉴·코드 관리", "columns": ["그룹ID", "코드", "코드명", "정렬", "적용기간"], "searchFields": ["그룹ID", "코드명", "상위코드", "사용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO code_detail (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-018', 'CMN-FR-018', '코드 사용 관리', 'code_detail', 'PROCESS_STATUS.SUBMITTED', 18, 'ACTIVE', '{"route": "/admin/code-usage", "apiPath": "/api/admin/code-usage", "operationId": "listCodeUsage", "menuGroup": "메뉴·코드 관리", "columns": ["코드", "사용여부", "적용시작", "적용종료", "신규선택"], "searchFields": ["코드그룹", "코드", "사용여부", "적용일"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO system_setting (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-019', 'CMN-FR-019', '공통 환경설정', 'system_setting', 'REQ-019-019', 19, 'ACTIVE', '{"route": "/admin/system-settings", "apiPath": "/api/admin/system-settings", "operationId": "listSystemSettings", "menuGroup": "환경·콘텐츠 관리", "columns": ["설정키", "값", "설명", "적용범위", "수정일"], "searchFields": ["설정키", "분류", "변경일"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO base_year (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-020', 'CMN-FR-020', '기준연도 관리', 'base_year', 'REQ-020-020', 20, 'ACTIVE', '{"route": "/admin/base-years", "apiPath": "/api/admin/base-years", "operationId": "listBaseYears", "menuGroup": "환경·콘텐츠 관리", "columns": ["연도", "현재", "기본", "복사정책", "초기화"], "searchFields": ["연도", "현재여부", "기본여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO file_policy (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-021', 'CMN-FR-021', '파일정책 관리', 'file_policy', 'REQ-021-021', 21, 'ACTIVE', '{"route": "/admin/file-policies", "apiPath": "/api/admin/file-policies", "operationId": "listFilePolicies", "menuGroup": "파일·Excel 운영", "columns": ["업무구분", "허용확장자", "최대용량", "첨부개수", "악성검사"], "searchFields": ["업무구분", "확장자", "악성검사"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO message_template (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-022', 'CMN-FR-022', '메시지 관리', 'message_template', 'REQ-022-022', 22, 'ACTIVE', '{"route": "/admin/messages", "apiPath": "/api/admin/messages", "operationId": "listMessages", "menuGroup": "환경·콘텐츠 관리", "columns": ["코드", "문구", "context", "화면", "사용"], "searchFields": ["메시지코드", "context", "문구"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO notice (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-023', 'CMN-FR-023', '공지사항 관리', 'notice', 'REQ-023-023', 23, 'ACTIVE', '{"route": "/admin/notices", "apiPath": "/api/admin/notices", "operationId": "listNotices", "menuGroup": "환경·콘텐츠 관리", "columns": ["제목", "중요", "게시기간", "대상", "첨부"], "searchFields": ["제목", "게시상태", "대상역할", "기간"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO help_topic (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-024', 'CMN-FR-024', '도움말 관리', 'help_topic', 'REQ-024-024', 24, 'ACTIVE', '{"route": "/admin/help-topics", "apiPath": "/api/admin/help-topics", "operationId": "listHelpTopics", "menuGroup": "환경·콘텐츠 관리", "columns": ["화면ID", "제목", "FAQ수", "담당부서", "연락처"], "searchFields": ["화면ID", "키워드", "담당부서"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO manual_version (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-025', 'CMN-FR-025', '매뉴얼 관리', 'manual_version', 'REQ-025-025', 25, 'ACTIVE', '{"route": "/admin/manuals", "apiPath": "/api/admin/manuals", "operationId": "listManuals", "menuGroup": "환경·콘텐츠 관리", "columns": ["제목", "버전", "대상역할", "시행일", "최신"], "searchFields": ["대상", "버전", "시행일", "최신여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO permission_decision (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-026', NULL, '권한 공통 검증', 'permission_decision', 'REQ-026-026', 26, 'ACTIVE', '{"route": "/admin/security/permissions", "apiPath": "/api/me/permissions", "operationId": "getMyPermissions", "menuGroup": "역할·권한 관리", "columns": ["역할", "메뉴", "기능", "데이터범위", "결정"], "searchFields": ["내 권한 새로고침"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO audit_log (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-027', NULL, '감사 및 변경 이력', 'audit_log', 'REQ-027-027', 27, 'ACTIVE', '{"route": "/admin/audit/logs", "apiPath": "/api/admin/audit-logs", "operationId": "listAuditLogs", "menuGroup": "감사·운영 관리", "columns": ["일시", "처리자", "action", "대상", "요청ID", "사유"], "searchFields": ["처리자", "대상자", "action", "기간", "요청ID"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO code_detail (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-028', NULL, '공통코드 불변 규칙', 'code_detail', 'PROCESS_STATUS.SUBMITTED', 28, 'ACTIVE', '{"route": "/admin/codes/usage", "apiPath": "/api/admin/code-usage/PROCESS_STATUS.SUBMITTED", "operationId": "updateCodeUsage", "menuGroup": "메뉴·코드 관리", "columns": ["codeId", "코드명", "사용중", "사용여부", "종료일"], "searchFields": ["codeId", "사용중", "사용여부"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO ui_state_rule (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-029', NULL, '공통 화면 UX', 'ui_state_rule', 'REQ-029-029', 29, 'ACTIVE', '{"route": "/admin/ui/states", "apiPath": "/api/ui/state-catalog", "operationId": "getUiStateCatalog", "menuGroup": "공통 UI/시스템", "columns": ["상태", "표준문구", "CTA", "requestId표시", "적용화면"], "searchFields": ["상태유형", "문구"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO excel_upload_job (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-030', NULL, 'Excel 업로드 처리', 'excel_upload_job', 'REQ-030-030', 30, 'ACTIVE', '{"route": "/admin/excel/uploads", "apiPath": "/api/admin/excel/uploads", "operationId": "createExcelUpload", "menuGroup": "파일·Excel 운영", "columns": ["uploadId", "상태", "전체행", "정상행", "오류행", "요청ID"], "searchFields": ["업무구분", "템플릿", "파일선택"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false, "uploadId": "UPLOAD-SEED", "totalRows": 10, "validRows": 9, "errorRows": 1, "appliedRows": 0, "status": "VALIDATION_FAILED"}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO file_attachment (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-031', NULL, '첨부파일 보안', 'file_attachment', 'REQ-031-031', 31, 'ACTIVE', '{"route": "/files", "apiPath": "/api/files", "operationId": "createFile", "menuGroup": "파일·Excel 운영", "columns": ["원본명", "확장자", "크기", "등록자", "검사상태", "삭제상태"], "searchFields": ["업무구분", "파일명", "크기"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false, "originalName": "평가자료_증빙.pdf", "extension": "pdf", "size": 1200000, "malwareScanStatus": "CLEAN", "deleted": false, "storagePathExposed": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO request_trace (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-032', NULL, '서버 검증 및 요청 추적', 'request_trace', 'REQ-032-032', 32, 'ACTIVE', '{"route": "/admin/observability/request-traces", "apiPath": "/api/admin/request-traces", "operationId": "getRequestTrace", "menuGroup": "감사·운영 관리", "columns": ["요청ID", "Endpoint", "상태", "검증결과", "오류"], "searchFields": ["requestId", "기간", "처리자", "endpoint"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO quality_gate_result (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-033', NULL, '품질 속성 준수', 'quality_gate_result', 'REQ-033-033', 33, 'ACTIVE', '{"route": "/admin/quality-gates", "apiPath": "/api/admin/quality-gates", "operationId": "getQualityGateStatus", "menuGroup": "감사·운영 관리", "columns": ["Gate", "결과", "증거", "심각도", "갱신일"], "searchFields": ["gate", "severity", "status"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO batch_job (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-034', NULL, '배치 운영 경계', 'batch_job', 'REQ-034-034', 34, 'ACTIVE', '{"route": "/admin/batch/jobs", "apiPath": "/api/admin/batch-jobs", "operationId": "listBatchJobs", "menuGroup": "감사·운영 관리", "columns": ["Job ID", "이름", "스케줄", "최근상태", "재처리"], "searchFields": ["jobId", "status", "retryable", "기간"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO korus_user_snapshot (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-035', NULL, 'KORUS 조회 전용 경계', 'korus_user_snapshot', 'REQ-035-035', 35, 'ACTIVE', '{"route": "/admin/korus/users", "apiPath": "/api/korus-snapshots/users", "operationId": "listKorusUsers", "menuGroup": "사용자·조직 관리", "columns": ["교번", "성명", "소속", "직급", "재직상태", "Read-only"], "searchFields": ["교번", "성명", "소속", "재직상태"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": true}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO health_status (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-036', NULL, '기술스택 및 필수 산출물 계약', 'health_status', 'REQ-036-036', 36, 'ACTIVE', '{"route": "/health", "apiPath": "/api/health", "operationId": "getHealth", "menuGroup": "공통 UI/시스템", "columns": ["service", "database", "version", "timestamp", "stack"], "searchFields": ["상태 새로고침"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
INSERT INTO ui_reference_contract (canonical_id, source_id, title, entity_name, business_key, display_order, status, payload, created_by, updated_by) VALUES ('REQ-037', NULL, '레퍼런스 디자인 적용 계약', 'ui_reference_contract', 'REQ-037-037', 37, 'ACTIVE', '{"route": "/admin/ui/reference", "apiPath": "/api/ui/reference-contract", "operationId": "getUiReferenceContract", "menuGroup": "공통 UI/시스템", "columns": ["영역", "규칙", "색상", "간격", "반응형"], "searchFields": ["디자인 원칙"], "requestId": "req-seed-20260724", "enabled": true, "readOnly": false}'::jsonb, 'seed', 'seed') ON CONFLICT (business_key) DO UPDATE SET title = EXCLUDED.title, payload = EXCLUDED.payload, updated_at = now();
