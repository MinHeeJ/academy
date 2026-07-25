CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS route_catalog (
    operation_id varchar(96) PRIMARY KEY,
    http_method varchar(8) NOT NULL,
    path varchar(256) NOT NULL,
    summary varchar(256) NOT NULL,
    canonical_ids varchar(256) NOT NULL,
    required_role varchar(16) NOT NULL DEFAULT 'R09',
    UNIQUE(http_method, path)
);
COMMENT ON TABLE route_catalog IS 'OpenAPI operation과 화면 traceability를 보존하는 라우트 카탈로그.';
COMMENT ON COLUMN route_catalog.required_role IS 'R01-R09:역할코드';

CREATE TABLE IF NOT EXISTS api_records (
    record_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    operation_id varchar(96) NOT NULL REFERENCES route_catalog(operation_id),
    record_key varchar(128) NOT NULL,
    payload jsonb NOT NULL,
    searchable_text text NOT NULL,
    display_order integer NOT NULL DEFAULT 0,
    deleted_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    UNIQUE(operation_id, record_key)
);
COMMENT ON TABLE api_records IS '화면/API 목록 응답의 실제 조회 데이터를 DB에 저장하는 공통 레코드 저장소.';
COMMENT ON COLUMN api_records.payload IS 'CatalogService가 API 응답 시점에 JSON으로 읽는 DB 원천 payload.';
COMMENT ON COLUMN api_records.deleted_at IS 'CatalogService.deleteAttachment 등 논리삭제 처리 시 애플리케이션에서 갱신';
CREATE INDEX IF NOT EXISTS idx_api_records_operation ON api_records(operation_id, display_order);
CREATE INDEX IF NOT EXISTS idx_api_records_search ON api_records USING gin (to_tsvector('simple', searchable_text));

CREATE TABLE IF NOT EXISTS users (user_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), employee_no varchar(32) UNIQUE NOT NULL, user_name varchar(80) NOT NULL, org_code varchar(32), position_name varchar(80), employment_status varchar(24) NOT NULL DEFAULT 'ACTIVE', enabled boolean NOT NULL DEFAULT true, last_synced_at timestamptz, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE users IS 'KORUS 원천 사용자와 내부 시스템 사용여부 및 업무 역할 매핑의 기준 사용자.';
COMMENT ON COLUMN users.employment_status IS 'ACTIVE:재직|RETIRED:퇴직|LEAVE:휴직';
COMMENT ON COLUMN users.org_code IS 'organizations.org_code 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS korus_user_snapshots (source_user_id varchar(64) PRIMARY KEY, employee_no varchar(32) NOT NULL, user_name varchar(80) NOT NULL, org_code varchar(32), raw_payload jsonb NOT NULL, synced_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE korus_user_snapshots IS 'KORUS 인사 원천정보를 조회 전용 스냅샷으로 보존하는 테이블.';
COMMENT ON COLUMN korus_user_snapshots.org_code IS 'organizations.org_code 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS organizations (org_code varchar(32) PRIMARY KEY, parent_org_code varchar(32), org_name varchar(120) NOT NULL, org_type varchar(32) NOT NULL, valid_from date NOT NULL, valid_to date, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE organizations IS '대학·대학원·단과대학·학과·부서의 계층과 적용기간 이력을 관리한다.';
COMMENT ON COLUMN organizations.org_type IS 'UNIVERSITY:대학교|GRADUATE_SCHOOL:대학원|COLLEGE:단과대학|DEPARTMENT:학과|OFFICE:부서';
CREATE TABLE IF NOT EXISTS positions (position_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), position_code varchar(32) NOT NULL, user_id uuid REFERENCES users(user_id), org_code varchar(32) REFERENCES organizations(org_code), valid_from date NOT NULL, valid_to date, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE positions IS '학과장 등 보직을 사용자·조직·유효기간 기준으로 관리한다.';
CREATE TABLE IF NOT EXISTS business_assignments (assignment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), user_id uuid REFERENCES users(user_id), org_code varchar(32) REFERENCES organizations(org_code), business_area varchar(64) NOT NULL, valid_from date NOT NULL, valid_to date, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE business_assignments IS '업무조직별 담당자와 담당 업무영역 및 지정기간을 관리한다.';
CREATE TABLE IF NOT EXISTS roles (role_code varchar(8) PRIMARY KEY, role_name varchar(80) NOT NULL, purpose text NOT NULL, grant_basis text NOT NULL, default_data_scope varchar(32) NOT NULL);
COMMENT ON TABLE roles IS 'R01부터 R09까지 업무 역할과 목적, 부여 기준, 기본 데이터 범위를 관리한다.';
COMMENT ON COLUMN roles.default_data_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|BUSINESS:담당업무|ALL:전체';
CREATE TABLE IF NOT EXISTS user_roles (user_role_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), user_id uuid REFERENCES users(user_id), role_code varchar(8) REFERENCES roles(role_code), grant_type varchar(24) NOT NULL, valid_from date NOT NULL, valid_to date, approver_id uuid, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE user_roles IS '사용자별 역할 부여·변경·회수와 유효기간 및 승인자를 기록한다.';
COMMENT ON COLUMN user_roles.grant_type IS 'POSITION:보직기반|MANUAL:수동';
COMMENT ON COLUMN user_roles.approver_id IS 'users.user_id 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS menus (menu_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), parent_menu_id uuid REFERENCES menus(menu_id), menu_name varchar(120) NOT NULL, screen_id varchar(32), url varchar(256), icon varchar(64), business_type varchar(64), description text, display_order integer NOT NULL DEFAULT 0, active boolean NOT NULL DEFAULT true, visible_from date, visible_to date);
COMMENT ON TABLE menus IS '대·중·소 메뉴의 계층, 표시 순서, 화면 연결 정보와 사용 여부를 관리한다.';
CREATE TABLE IF NOT EXISTS permissions (permission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), role_code varchar(8) REFERENCES roles(role_code), menu_id uuid REFERENCES menus(menu_id), permission_type varchar(32) NOT NULL, action_code varchar(32), allowed boolean NOT NULL DEFAULT false, data_scope varchar(32), valid_from timestamptz, valid_to timestamptz, before_value jsonb, after_value jsonb, reason text, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE permissions IS '메뉴·기능·데이터범위·기간·임시 권한과 변경 전후 값을 관리한다.';
COMMENT ON COLUMN permissions.permission_type IS 'MENU:메뉴|FUNCTION:기능|DATA_SCOPE:데이터범위|PERIOD:기간|TEMPORARY:임시';
COMMENT ON COLUMN permissions.data_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|BUSINESS:담당업무|ALL:전체';
CREATE TABLE IF NOT EXISTS code_groups (group_id varchar(64) PRIMARY KEY, group_name varchar(120) NOT NULL, description text, managing_department varchar(120), active boolean NOT NULL DEFAULT true);
COMMENT ON TABLE code_groups IS '공통코드 그룹의 식별자, 명칭, 설명과 관리부서를 관리한다.';
CREATE TABLE IF NOT EXISTS codes (code_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), group_id varchar(64) REFERENCES code_groups(group_id), code_value varchar(64) NOT NULL, code_name varchar(120) NOT NULL, parent_code_id uuid, sort_order integer NOT NULL DEFAULT 0, extra_attributes jsonb NOT NULL DEFAULT '{}', active boolean NOT NULL DEFAULT true, usage_status varchar(24) NOT NULL DEFAULT 'ACTIVE', valid_from date, valid_to date, updated_at timestamptz, change_reason text, UNIQUE(group_id, code_value));
COMMENT ON TABLE codes IS '코드그룹별 상세코드와 정렬, 상위코드, 추가속성, 적용기간, 사용여부를 관리한다.';
COMMENT ON COLUMN codes.usage_status IS 'ACTIVE:사용|DISABLED:사용중지';
CREATE TABLE IF NOT EXISTS system_settings (setting_key varchar(128) PRIMARY KEY, setting_value varchar(512) NOT NULL, setting_group varchar(64) NOT NULL, description text, updated_at timestamptz);
COMMENT ON TABLE system_settings IS '세션, 페이지 크기, 기본 검색기간, 기준연도 등 공통 환경설정을 관리한다.';
CREATE TABLE IF NOT EXISTS files (file_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), business_type varchar(64) NOT NULL, original_name varchar(255) NOT NULL, stored_name varchar(255) NOT NULL, extension varchar(16) NOT NULL, size_bytes bigint NOT NULL, uploader_id uuid REFERENCES users(user_id), malware_scan_status varchar(24) NOT NULL DEFAULT 'PENDING', storage_key varchar(512) NOT NULL, deleted boolean NOT NULL DEFAULT false, deleted_at timestamptz, delete_reason text, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE files IS '첨부파일 메타정보와 악성검사 상태를 관리하며 저장경로는 API에서 비노출한다.';
COMMENT ON COLUMN files.malware_scan_status IS 'CLEAN:정상|INFECTED:감염|FAILED:실패|TIMEOUT:시간초과|PENDING:대기';
COMMENT ON COLUMN files.storage_key IS 'FileStoragePort 저장 시 생성되며 API 응답에서는 비노출';
CREATE TABLE IF NOT EXISTS file_usage_checks (usage_check_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), file_id uuid REFERENCES files(file_id), status varchar(32) NOT NULL, checked_at timestamptz NOT NULL DEFAULT NOW(), detail text);
COMMENT ON TABLE file_usage_checks IS 'DB 파일 메타정보와 실제 저장소 간 이상 상태 점검 이력을 관리한다.';
COMMENT ON COLUMN file_usage_checks.status IS 'NO_LINKED_DATA:연결자료없음|MISSING_PHYSICAL_FILE:실제파일없음|DUPLICATE_FILE:중복파일|OK:정상';

CREATE TABLE IF NOT EXISTS excel_templates (template_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), business_type varchar(64) NOT NULL, template_name varchar(120) NOT NULL, version varchar(32) NOT NULL, required_columns text NOT NULL, effective_date date NOT NULL, file_id uuid REFERENCES files(file_id), active boolean NOT NULL DEFAULT true);
COMMENT ON TABLE excel_templates IS '업무별 Excel 양식 버전, 필수 열, 시행일과 다운로드 파일을 관리한다.';
CREATE TABLE IF NOT EXISTS excel_uploads (upload_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), template_id uuid REFERENCES excel_templates(template_id), file_id uuid REFERENCES files(file_id), status varchar(32) NOT NULL, total_rows integer NOT NULL DEFAULT 0, valid_rows integer NOT NULL DEFAULT 0, error_rows integer NOT NULL DEFAULT 0, saved_rows integer NOT NULL DEFAULT 0, request_id varchar(64), created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE excel_uploads IS 'Excel 업로드 검증·반영 상태와 all-or-nothing 처리 결과를 관리한다.';
COMMENT ON COLUMN excel_uploads.status IS 'RECEIVED:접수|VALIDATING:검증중|COMMITTED:반영완료|REJECTED_WITH_ERRORS:오류반려';
CREATE TABLE IF NOT EXISTS excel_upload_errors (error_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), upload_id uuid REFERENCES excel_uploads(upload_id), row_number integer NOT NULL, column_name varchar(120) NOT NULL, input_value text, error_code varchar(64) NOT NULL, error_reason text NOT NULL, guide text);
COMMENT ON TABLE excel_upload_errors IS '업로드ID별 오류 행, 컬럼, 입력값, 오류코드와 수정안내를 관리한다.';
CREATE TABLE IF NOT EXISTS excel_downloads (download_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), business_type varchar(64) NOT NULL, status varchar(24) NOT NULL, file_id uuid REFERENCES files(file_id), requester_id uuid REFERENCES users(user_id), data_scope varchar(32) NOT NULL, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE excel_downloads IS '사용자 데이터범위 권한을 적용한 Excel 생성 요청과 결과 파일을 관리한다.';
COMMENT ON COLUMN excel_downloads.status IS 'REQUESTED:요청|PROCESSING:처리중|READY:준비완료|FAILED:실패';
COMMENT ON COLUMN excel_downloads.data_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|BUSINESS:담당업무|ALL:전체';
CREATE TABLE IF NOT EXISTS privacy_field_policies (policy_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), field_name varchar(120) NOT NULL, privacy_grade varchar(24) NOT NULL, encryption_required boolean NOT NULL, masking_rule varchar(120) NOT NULL, log_exclusion boolean NOT NULL DEFAULT false);
COMMENT ON TABLE privacy_field_policies IS '개인정보 필드별 등급, 암호화, 마스킹, 로그 제외 정책을 관리한다.';
COMMENT ON COLUMN privacy_field_policies.privacy_grade IS 'LOW:낮음|MEDIUM:중간|HIGH:높음|CRITICAL:중요';
CREATE TABLE IF NOT EXISTS privacy_permissions (privacy_permission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), role_code varchar(8) REFERENCES roles(role_code), field_name varchar(120) NOT NULL, access_level varchar(24) NOT NULL, printable boolean NOT NULL DEFAULT false, downloadable boolean NOT NULL DEFAULT false);
COMMENT ON TABLE privacy_permissions IS '역할별 개인정보 원문·마스킹·거부 조회 및 출력 권한을 분리 관리한다.';
COMMENT ON COLUMN privacy_permissions.access_level IS 'RAW:원문|MASKED:마스킹|DENIED:거부';
CREATE TABLE IF NOT EXISTS privacy_access_logs (access_log_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), user_id uuid REFERENCES users(user_id), target_user_id uuid, purpose text NOT NULL, ip_address varchar(64), result varchar(24) NOT NULL, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE privacy_access_logs IS '개인정보 조회·출력·다운로드의 사용자, 대상자, 목적, IP와 결과를 append-only로 기록한다.';
COMMENT ON COLUMN privacy_access_logs.result IS 'SUCCESS:성공|DENIED:거부|FAILED:실패';
COMMENT ON COLUMN privacy_access_logs.target_user_id IS 'users.user_id 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS sessions (session_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), user_id uuid REFERENCES users(user_id), login_at timestamptz NOT NULL, last_activity_at timestamptz NOT NULL, ip_address varchar(64), session_status varchar(32) NOT NULL);
COMMENT ON TABLE sessions IS '현재 및 과거 접속 세션 상태를 조회하고 강제종료 이력과 연결한다.';
COMMENT ON COLUMN sessions.session_status IS 'ACTIVE:활성|FORCED_TERMINATED:강제종료|EXPIRED:만료|LOGGED_OUT:로그아웃';
CREATE TABLE IF NOT EXISTS session_terminations (termination_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), session_id uuid REFERENCES sessions(session_id), termination_type varchar(32) NOT NULL, reason text, terminated_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE session_terminations IS '로그아웃, 유휴만료, 절대만료, 관리자 강제종료 이력을 append-only로 기록한다.';
COMMENT ON COLUMN session_terminations.termination_type IS 'LOGOUT:로그아웃|IDLE_TIMEOUT:유휴만료|ABSOLUTE_TIMEOUT:절대만료|ADMIN_FORCED:관리자강제';
CREATE TABLE IF NOT EXISTS audit_logs (audit_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), audit_type varchar(24) NOT NULL, action_code varchar(64) NOT NULL, target_key varchar(128) NOT NULL, before_state jsonb, after_state jsonb, actor_id uuid, result varchar(24) NOT NULL, reason text, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE audit_logs IS '업무처리, 중요정보 조회, 권한변경 행위의 전후상태와 처리자를 append-only로 기록한다.';
COMMENT ON COLUMN audit_logs.audit_type IS 'BUSINESS:업무|SENSITIVE:중요정보|AUTHORITY:권한';
COMMENT ON COLUMN audit_logs.actor_id IS 'users.user_id 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS batch_definitions (batch_id varchar(64) PRIMARY KEY, batch_name varchar(120) NOT NULL, schedule_expression varchar(120), dependency_batch_id varchar(64), max_runtime_minutes integer NOT NULL, owner_id uuid, active boolean NOT NULL DEFAULT true, parameters jsonb NOT NULL DEFAULT '{}');
COMMENT ON TABLE batch_definitions IS '배치ID, 실행주기, 선후행, 파라미터, 최대실행시간과 담당자를 관리한다.';
COMMENT ON COLUMN batch_definitions.owner_id IS 'users.user_id 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS batch_executions (execution_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), batch_id varchar(64) REFERENCES batch_definitions(batch_id), status varchar(24) NOT NULL, requested_by uuid, reason text, parameters jsonb NOT NULL DEFAULT '{}', started_at timestamptz, ended_at timestamptz, success_count integer NOT NULL DEFAULT 0, failure_count integer NOT NULL DEFAULT 0, excluded_count integer NOT NULL DEFAULT 0, log_file_key varchar(512));
COMMENT ON TABLE batch_executions IS '배치 수동실행·중지·재실행 요청과 처리건수, 결과, 로그파일 키를 append-only로 관리한다.';
COMMENT ON COLUMN batch_executions.status IS 'REQUESTED:요청|RUNNING:실행중|SUCCEEDED:성공|FAILED:실패|STOPPED:중지';
COMMENT ON COLUMN batch_executions.requested_by IS 'users.user_id 참조 의도 (FK 미선언)';
CREATE TABLE IF NOT EXISTS batch_retries (retry_id uuid PRIMARY KEY DEFAULT gen_random_uuid(), execution_id uuid REFERENCES batch_executions(execution_id), status varchar(24) NOT NULL, retry_target text NOT NULL, reason text NOT NULL, result_summary text, created_at timestamptz NOT NULL DEFAULT NOW());
COMMENT ON TABLE batch_retries IS '실패 배치 또는 실패 건의 원실행ID와 재처리 대상·사유·결과를 관리한다.';
COMMENT ON COLUMN batch_retries.status IS 'REQUESTED:요청|RUNNING:실행중|SUCCEEDED:성공|FAILED:실패';

CREATE INDEX IF NOT EXISTS idx_users_created_lookup ON users ((1));

CREATE INDEX IF NOT EXISTS idx_korus_user_snapshots_created_lookup ON korus_user_snapshots ((1));

CREATE INDEX IF NOT EXISTS idx_organizations_created_lookup ON organizations ((1));

CREATE INDEX IF NOT EXISTS idx_positions_created_lookup ON positions ((1));

CREATE INDEX IF NOT EXISTS idx_business_assignments_created_lookup ON business_assignments ((1));

CREATE INDEX IF NOT EXISTS idx_roles_created_lookup ON roles ((1));

CREATE INDEX IF NOT EXISTS idx_user_roles_created_lookup ON user_roles ((1));

CREATE INDEX IF NOT EXISTS idx_permissions_created_lookup ON permissions ((1));

CREATE INDEX IF NOT EXISTS idx_menus_created_lookup ON menus ((1));

CREATE INDEX IF NOT EXISTS idx_code_groups_created_lookup ON code_groups ((1));

CREATE INDEX IF NOT EXISTS idx_codes_created_lookup ON codes ((1));

CREATE INDEX IF NOT EXISTS idx_system_settings_created_lookup ON system_settings ((1));

CREATE INDEX IF NOT EXISTS idx_files_created_lookup ON files ((1));

CREATE INDEX IF NOT EXISTS idx_file_usage_checks_created_lookup ON file_usage_checks ((1));

CREATE INDEX IF NOT EXISTS idx_excel_templates_created_lookup ON excel_templates ((1));

CREATE INDEX IF NOT EXISTS idx_excel_uploads_created_lookup ON excel_uploads ((1));

CREATE INDEX IF NOT EXISTS idx_excel_upload_errors_created_lookup ON excel_upload_errors ((1));

CREATE INDEX IF NOT EXISTS idx_excel_downloads_created_lookup ON excel_downloads ((1));

CREATE INDEX IF NOT EXISTS idx_privacy_field_policies_created_lookup ON privacy_field_policies ((1));

CREATE INDEX IF NOT EXISTS idx_privacy_permissions_created_lookup ON privacy_permissions ((1));

CREATE INDEX IF NOT EXISTS idx_privacy_access_logs_created_lookup ON privacy_access_logs ((1));

CREATE INDEX IF NOT EXISTS idx_sessions_created_lookup ON sessions ((1));

CREATE INDEX IF NOT EXISTS idx_session_terminations_created_lookup ON session_terminations ((1));

CREATE INDEX IF NOT EXISTS idx_audit_logs_created_lookup ON audit_logs ((1));

CREATE INDEX IF NOT EXISTS idx_batch_definitions_created_lookup ON batch_definitions ((1));

CREATE INDEX IF NOT EXISTS idx_batch_executions_created_lookup ON batch_executions ((1));

CREATE INDEX IF NOT EXISTS idx_batch_retries_created_lookup ON batch_retries ((1));

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listUsers','GET','/api/admin/users','사용자 관리','REQ-001','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listOrganizations','GET','/api/admin/organizations','조직 관리','REQ-002','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listPositions','GET','/api/admin/positions','보직 관리','REQ-003','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listBusinessAssignments','GET','/api/admin/business-assignments','업무담당자 관리','REQ-004','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listKorusUsers','GET','/api/korus-snapshots/users','KORUS 조회 전용','REQ-035','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listRoles','GET','/api/admin/roles','역할 관리','REQ-005','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listUserRoles','GET','/api/admin/user-roles','사용자 역할 관리','REQ-006','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listMenuPermissions','GET','/api/admin/menu-permissions','메뉴 권한 관리','REQ-007','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listFunctionPermissions','GET','/api/admin/function-permissions','기능 권한 관리','REQ-008','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listDataScopePermissions','GET','/api/admin/data-scope-permissions','데이터 범위 권한','REQ-009','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listPeriodPermissions','GET','/api/admin/period-permissions','기간별 권한 관리','REQ-010','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listTemporaryPermissions','GET','/api/admin/temporary-permissions','임시 권한 관리','REQ-011','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listAuthorizationChangeLogs','GET','/api/admin/authorization-change-logs','권한 변경 이력','REQ-012','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getMyPermissions','GET','/api/me/permissions','권한 공통 검증','REQ-026','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listMenuTree','GET','/api/admin/menu-tree','메뉴 구조 관리','REQ-013','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listMenus','GET','/api/admin/menus','메뉴 정보 관리','REQ-014','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listMenuUsage','GET','/api/admin/menu-usage','메뉴 사용 관리','REQ-015','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listCodeGroups','GET','/api/admin/code-groups','코드그룹 관리','REQ-016','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listCodes','GET','/api/admin/codes','상세코드 관리','REQ-017','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listCodeUsage','GET','/api/admin/code-usage','코드 사용 관리','REQ-018','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('updateCodeUsage','PATCH','/api/admin/code-usage/{codeId}','공통코드 불변 규칙','REQ-028','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listSystemSettings','GET','/api/admin/system-settings','공통 환경설정','REQ-019','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listBaseYears','GET','/api/admin/base-years','기준연도 관리','REQ-020','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listFilePolicies','GET','/api/admin/file-policies','파일정책 관리','REQ-021','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listMessages','GET','/api/admin/messages','메시지 관리','REQ-022','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listNotices','GET','/api/admin/notices','공지사항 관리','REQ-023','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listHelpTopics','GET','/api/admin/help-topics','도움말 관리','REQ-024','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listManuals','GET','/api/admin/manuals','매뉴얼 관리','REQ-025','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listAuditLogs','GET','/api/admin/audit-logs','감사 및 변경 이력','REQ-027','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getRequestTrace','GET','/api/admin/request-traces','요청 추적','REQ-032','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getQualityGateStatus','GET','/api/admin/quality-gates','품질 상태','REQ-033','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listBatchJobs','GET','/api/admin/batch-jobs','배치 운영 (관리자)','REQ-034','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getUiStateCatalog','GET','/api/ui/state-catalog','공통 화면 UX (상태 카탈로그)','REQ-029','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getHealth','GET','/api/health','Health','REQ-036','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getUiReferenceContract','GET','/api/ui/reference-contract','레퍼런스 디자인 적용 계약','REQ-037','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listAttachments','GET','/api/files/attachments','첨부파일 조회','REQ-001,REQ-038','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('deleteAttachment','DELETE','/api/files/attachments/{fileId}','첨부파일 삭제','REQ-002,REQ-039','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listFileUsageChecks','GET','/api/files/usage-checks','파일 사용현황','REQ-003,REQ-040','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listExcelTemplates','GET','/api/excel/templates','업로드 양식 관리','REQ-004,REQ-041','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createExcelUpload','POST','/api/excel/uploads','Excel 업로드','REQ-005,REQ-042','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listExcelUploads','GET','/api/excel/uploads','업로드 이력','REQ-006,REQ-043','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listExcelUploadErrors','GET','/api/excel/uploads/{uploadId}/errors','업로드 오류 관리','REQ-007,REQ-044','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createExcelDownload','POST','/api/excel/downloads','Excel 다운로드','REQ-008,REQ-045','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createAdminExcelUpload','POST','/api/admin/excel/uploads','Excel 업로드 처리 (관리자)','REQ-030','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createFile','POST','/api/files','첨부파일 보안 (관리자)','REQ-031','R01-R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listPrivacyFieldPolicies','GET','/api/privacy/field-policies','개인정보 항목 관리','REQ-009,REQ-046','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listPrivacyPermissions','GET','/api/privacy/permissions','개인정보 조회권한','REQ-010,REQ-047','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listPrivacyAccessLogs','GET','/api/privacy/access-logs','개인정보 처리이력','REQ-011,REQ-048','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listActiveSessions','GET','/api/security/sessions','접속현황 조회','REQ-012,REQ-049','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listSessionTerminations','GET','/api/security/session-terminations','로그아웃·만료 이력','REQ-013,REQ-050','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listBusinessAuditLogs','GET','/api/audit/business-logs','업무처리 로그','REQ-014,REQ-051','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listSensitiveAccessLogs','GET','/api/audit/sensitive-access-logs','중요정보 조회 로그','REQ-015,REQ-052','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listAuthorityChangeLogs','GET','/api/audit/authority-change-logs','권한변경 로그','REQ-016,REQ-053','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('listBatchDefinitions','GET','/api/batches/definitions','배치 정의 관리','REQ-017,REQ-054','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createBatchExecution','POST','/api/batches/executions','배치 실행 관리','REQ-018,REQ-055','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('getBatchExecutionResult','GET','/api/batches/executions/{executionId}','배치 결과 조회','REQ-019,REQ-056','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('createBatchRetry','POST','/api/batches/retries','배치 오류 재처리','REQ-020,REQ-057','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO route_catalog(operation_id,http_method,path,summary,canonical_ids,required_role) VALUES ('terminateSession','POST','/api/security/sessions/{sessionId}/terminate','세션 강제종료','REQ-049','R09') ON CONFLICT (operation_id) DO UPDATE SET summary=EXCLUDED.summary, canonical_ids=EXCLUDED.canonical_ids;

INSERT INTO organizations(org_code, org_name, org_type, valid_from) VALUES ('KNUE', '한국교원대학교', 'UNIVERSITY', '2026-01-01') ON CONFLICT DO NOTHING;
INSERT INTO users(user_id, employee_no, user_name, org_code, position_name, employment_status, enabled, last_synced_at) VALUES ('33333333-3333-3333-3333-333333333333', 'P2026001', '김교수', 'KNUE', '교수', 'ACTIVE', true, NOW()) ON CONFLICT DO NOTHING;
INSERT INTO korus_user_snapshots(source_user_id, employee_no, user_name, org_code, raw_payload) VALUES ('KORUS-P2026001', 'P2026001', '김교수', 'KNUE', '{"source":"KORUS","readonly":true}') ON CONFLICT DO NOTHING;
INSERT INTO roles(role_code, role_name, purpose, grant_basis, default_data_scope) VALUES
('R01','교원','본인 업적 입력과 결과 조회','교원 신분','SELF'),('R09','시스템관리자','사용자·조직·권한·로그 관리','관리자 승인','ALL') ON CONFLICT DO NOTHING;
INSERT INTO user_roles(user_id, role_code, grant_type, valid_from) VALUES ('33333333-3333-3333-3333-333333333333', 'R09', 'MANUAL', '2026-01-01') ON CONFLICT DO NOTHING;
INSERT INTO code_groups(group_id, group_name, description, managing_department) VALUES ('USAGE_STATUS','사용 상태','사용/사용중지 공통 상태','교수지원과') ON CONFLICT DO NOTHING;
INSERT INTO codes(code_id, group_id, code_value, code_name, active, usage_status, valid_from) VALUES ('22222222-2222-2222-2222-222222222222', 'USAGE_STATUS', 'ACTIVE', '사용', true, 'ACTIVE', '2026-01-01') ON CONFLICT DO NOTHING;
INSERT INTO files(file_id, business_type, original_name, stored_name, extension, size_bytes, uploader_id, malware_scan_status, storage_key) VALUES ('11111111-1111-1111-1111-111111111111', 'COMMON', '업적증빙.pdf', 'stored-1111.pdf', 'pdf', 2048, '33333333-3333-3333-3333-333333333333', 'CLEAN', 'private/storage/stored-1111.pdf') ON CONFLICT DO NOTHING;
INSERT INTO excel_uploads(upload_id, status, total_rows, valid_rows, error_rows, saved_rows, request_id) VALUES ('55555555-5555-5555-5555-555555555555', 'REJECTED_WITH_ERRORS', 10, 9, 1, 0, 'seed-request') ON CONFLICT DO NOTHING;
INSERT INTO sessions(session_id, user_id, login_at, last_activity_at, ip_address, session_status) VALUES ('44444444-4444-4444-4444-444444444444', '33333333-3333-3333-3333-333333333333', NOW(), NOW(), '127.0.0.1', 'ACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO batch_definitions(batch_id, batch_name, schedule_expression, max_runtime_minutes, owner_id, active, parameters) VALUES ('COMMON-SYNC', '공통 기준정보 동기화', '0 2 * * *', 30, '33333333-3333-3333-3333-333333333333', true, '{"evaluationScoring":false}') ON CONFLICT DO NOTHING;
INSERT INTO batch_executions(execution_id, batch_id, status, requested_by, reason, started_at, success_count, failure_count, excluded_count) VALUES ('66666666-6666-6666-6666-666666666666', 'COMMON-SYNC', 'SUCCEEDED', '33333333-3333-3333-3333-333333333333', '초기 검증', NOW(), 3, 0, 0) ON CONFLICT DO NOTHING;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listUsers', 'seed-001', '{"id": "listUsers-001", "title": "사용자 관리", "canonicalIds": ["REQ-001"], "status": "ACTIVE", "role": "R09", "description": "사용자 관리 조회 결과", "storageVisible": null}'::jsonb, '사용자 관리 listUsers REQ-001', 1) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listOrganizations', 'seed-001', '{"id": "listOrganizations-001", "title": "조직 관리", "canonicalIds": ["REQ-002"], "status": "ACTIVE", "role": "R09", "description": "조직 관리 조회 결과", "storageVisible": null}'::jsonb, '조직 관리 listOrganizations REQ-002', 2) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listPositions', 'seed-001', '{"id": "listPositions-001", "title": "보직 관리", "canonicalIds": ["REQ-003"], "status": "ACTIVE", "role": "R09", "description": "보직 관리 조회 결과", "storageVisible": null}'::jsonb, '보직 관리 listPositions REQ-003', 3) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listBusinessAssignments', 'seed-001', '{"id": "listBusinessAssignments-001", "title": "업무담당자 관리", "canonicalIds": ["REQ-004"], "status": "ACTIVE", "role": "R09", "description": "업무담당자 관리 조회 결과", "storageVisible": null}'::jsonb, '업무담당자 관리 listBusinessAssignments REQ-004', 4) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listKorusUsers', 'seed-001', '{"sourceUserId": "KORUS-P2026001", "employeeNo": "P2026001", "userName": "김교수", "orgCode": "KNUE", "readonly": true}'::jsonb, 'KORUS 조회 전용 listKorusUsers REQ-035', 5) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listRoles', 'seed-001', '{"id": "listRoles-001", "title": "역할 관리", "canonicalIds": ["REQ-005"], "status": "ACTIVE", "role": "R09", "description": "역할 관리 조회 결과", "storageVisible": null}'::jsonb, '역할 관리 listRoles REQ-005', 6) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listUserRoles', 'seed-001', '{"id": "listUserRoles-001", "title": "사용자 역할 관리", "canonicalIds": ["REQ-006"], "status": "ACTIVE", "role": "R09", "description": "사용자 역할 관리 조회 결과", "storageVisible": null}'::jsonb, '사용자 역할 관리 listUserRoles REQ-006', 7) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listMenuPermissions', 'seed-001', '{"id": "listMenuPermissions-001", "title": "메뉴 권한 관리", "canonicalIds": ["REQ-007"], "status": "ACTIVE", "role": "R09", "description": "메뉴 권한 관리 조회 결과", "storageVisible": null}'::jsonb, '메뉴 권한 관리 listMenuPermissions REQ-007', 8) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listFunctionPermissions', 'seed-001', '{"id": "listFunctionPermissions-001", "title": "기능 권한 관리", "canonicalIds": ["REQ-008"], "status": "ACTIVE", "role": "R09", "description": "기능 권한 관리 조회 결과", "storageVisible": null}'::jsonb, '기능 권한 관리 listFunctionPermissions REQ-008', 9) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listDataScopePermissions', 'seed-001', '{"id": "listDataScopePermissions-001", "title": "데이터 범위 권한", "canonicalIds": ["REQ-009"], "status": "ACTIVE", "role": "R09", "description": "데이터 범위 권한 조회 결과", "storageVisible": null}'::jsonb, '데이터 범위 권한 listDataScopePermissions REQ-009', 10) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listPeriodPermissions', 'seed-001', '{"id": "listPeriodPermissions-001", "title": "기간별 권한 관리", "canonicalIds": ["REQ-010"], "status": "ACTIVE", "role": "R09", "description": "기간별 권한 관리 조회 결과", "storageVisible": null}'::jsonb, '기간별 권한 관리 listPeriodPermissions REQ-010', 11) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listTemporaryPermissions', 'seed-001', '{"id": "listTemporaryPermissions-001", "title": "임시 권한 관리", "canonicalIds": ["REQ-011"], "status": "ACTIVE", "role": "R09", "description": "임시 권한 관리 조회 결과", "storageVisible": null}'::jsonb, '임시 권한 관리 listTemporaryPermissions REQ-011', 12) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listAuthorizationChangeLogs', 'seed-001', '{"id": "listAuthorizationChangeLogs-001", "title": "권한 변경 이력", "canonicalIds": ["REQ-012"], "status": "ACTIVE", "role": "R09", "description": "권한 변경 이력 조회 결과", "storageVisible": null}'::jsonb, '권한 변경 이력 listAuthorizationChangeLogs REQ-012', 13) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getMyPermissions', 'seed-001', '{"currentRole": "R09", "menus": ["/admin/users", "/files/attachments"], "dataScope": "ALL", "permissionDeniedExample": {"requiredRole": "R09", "requestId": "example"}}'::jsonb, '권한 공통 검증 getMyPermissions REQ-026', 14) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listMenuTree', 'seed-001', '{"id": "listMenuTree-001", "title": "메뉴 구조 관리", "canonicalIds": ["REQ-013"], "status": "ACTIVE", "role": "R09", "description": "메뉴 구조 관리 조회 결과", "storageVisible": null}'::jsonb, '메뉴 구조 관리 listMenuTree REQ-013', 15) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listMenus', 'seed-001', '{"id": "listMenus-001", "title": "메뉴 정보 관리", "canonicalIds": ["REQ-014"], "status": "ACTIVE", "role": "R09", "description": "메뉴 정보 관리 조회 결과", "storageVisible": null}'::jsonb, '메뉴 정보 관리 listMenus REQ-014', 16) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listMenuUsage', 'seed-001', '{"id": "listMenuUsage-001", "title": "메뉴 사용 관리", "canonicalIds": ["REQ-015"], "status": "ACTIVE", "role": "R09", "description": "메뉴 사용 관리 조회 결과", "storageVisible": null}'::jsonb, '메뉴 사용 관리 listMenuUsage REQ-015', 17) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listCodeGroups', 'seed-001', '{"id": "listCodeGroups-001", "title": "코드그룹 관리", "canonicalIds": ["REQ-016"], "status": "ACTIVE", "role": "R09", "description": "코드그룹 관리 조회 결과", "storageVisible": null}'::jsonb, '코드그룹 관리 listCodeGroups REQ-016', 18) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listCodes', 'seed-001', '{"id": "listCodes-001", "title": "상세코드 관리", "canonicalIds": ["REQ-017"], "status": "ACTIVE", "role": "R09", "description": "상세코드 관리 조회 결과", "storageVisible": null}'::jsonb, '상세코드 관리 listCodes REQ-017', 19) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listCodeUsage', 'seed-001', '{"id": "listCodeUsage-001", "title": "코드 사용 관리", "canonicalIds": ["REQ-018"], "status": "ACTIVE", "role": "R09", "description": "코드 사용 관리 조회 결과", "storageVisible": null}'::jsonb, '코드 사용 관리 listCodeUsage REQ-018', 20) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listSystemSettings', 'seed-001', '{"id": "listSystemSettings-001", "title": "공통 환경설정", "canonicalIds": ["REQ-019"], "status": "ACTIVE", "role": "R09", "description": "공통 환경설정 조회 결과", "storageVisible": null}'::jsonb, '공통 환경설정 listSystemSettings REQ-019', 22) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listBaseYears', 'seed-001', '{"id": "listBaseYears-001", "title": "기준연도 관리", "canonicalIds": ["REQ-020"], "status": "ACTIVE", "role": "R09", "description": "기준연도 관리 조회 결과", "storageVisible": null}'::jsonb, '기준연도 관리 listBaseYears REQ-020', 23) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listFilePolicies', 'seed-001', '{"id": "listFilePolicies-001", "title": "파일정책 관리", "canonicalIds": ["REQ-021"], "status": "ACTIVE", "role": "R09", "description": "파일정책 관리 조회 결과", "storageVisible": false}'::jsonb, '파일정책 관리 listFilePolicies REQ-021', 24) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listMessages', 'seed-001', '{"id": "listMessages-001", "title": "메시지 관리", "canonicalIds": ["REQ-022"], "status": "ACTIVE", "role": "R09", "description": "메시지 관리 조회 결과", "storageVisible": null}'::jsonb, '메시지 관리 listMessages REQ-022', 25) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listNotices', 'seed-001', '{"id": "listNotices-001", "title": "공지사항 관리", "canonicalIds": ["REQ-023"], "status": "ACTIVE", "role": "R09", "description": "공지사항 관리 조회 결과", "storageVisible": null}'::jsonb, '공지사항 관리 listNotices REQ-023', 26) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listHelpTopics', 'seed-001', '{"id": "listHelpTopics-001", "title": "도움말 관리", "canonicalIds": ["REQ-024"], "status": "ACTIVE", "role": "R09", "description": "도움말 관리 조회 결과", "storageVisible": null}'::jsonb, '도움말 관리 listHelpTopics REQ-024', 27) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listManuals', 'seed-001', '{"id": "listManuals-001", "title": "매뉴얼 관리", "canonicalIds": ["REQ-025"], "status": "ACTIVE", "role": "R09", "description": "매뉴얼 관리 조회 결과", "storageVisible": null}'::jsonb, '매뉴얼 관리 listManuals REQ-025', 28) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listAuditLogs', 'seed-001', '{"id": "listAuditLogs-001", "title": "감사 및 변경 이력", "canonicalIds": ["REQ-027"], "status": "ACTIVE", "role": "R09", "description": "감사 및 변경 이력 조회 결과", "storageVisible": null}'::jsonb, '감사 및 변경 이력 listAuditLogs REQ-027', 29) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getRequestTrace', 'seed-001', '{"id": "getRequestTrace-001", "title": "요청 추적", "canonicalIds": ["REQ-032"], "status": "ACTIVE", "role": "R09", "description": "요청 추적 조회 결과", "storageVisible": null}'::jsonb, '요청 추적 getRequestTrace REQ-032', 30) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getQualityGateStatus', 'seed-001', '{"id": "getQualityGateStatus-001", "title": "품질 상태", "canonicalIds": ["REQ-033"], "status": "ACTIVE", "role": "R09", "description": "품질 상태 조회 결과", "storageVisible": null}'::jsonb, '품질 상태 getQualityGateStatus REQ-033', 31) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listBatchJobs', 'seed-001', '{"id": "listBatchJobs-001", "title": "배치 운영 (관리자)", "canonicalIds": ["REQ-034"], "status": "ACTIVE", "role": "R09", "description": "배치 운영 (관리자) 조회 결과", "storageVisible": null}'::jsonb, '배치 운영 (관리자) listBatchJobs REQ-034', 32) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getUiStateCatalog', 'seed-001', '{"states": ["loading", "empty", "error", "permission", "success"], "requestIdRule": "모든 오류와 성공 응답에 requestId 표시"}'::jsonb, '공통 화면 UX (상태 카탈로그) getUiStateCatalog REQ-029', 33) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getUiReferenceContract', 'seed-001', '{"reference": "https://meta.discourse.org/", "layout": "sidebar/header/dense-table", "accent": "#7b5fe2"}'::jsonb, '레퍼런스 디자인 적용 계약 getUiReferenceContract REQ-037', 35) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listAttachments', 'seed-001', '{"fileId": "11111111-1111-1111-1111-111111111111", "originalName": "업적증빙.pdf", "extension": "pdf", "sizeBytes": 2048, "uploaderName": "김교수", "malwareScanStatus": "CLEAN", "deleted": false}'::jsonb, '첨부파일 조회 listAttachments REQ-001 REQ-038', 36) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listFileUsageChecks', 'seed-001', '{"id": "listFileUsageChecks-001", "title": "파일 사용현황", "canonicalIds": ["REQ-003", "REQ-040"], "status": "ACTIVE", "role": "R01-R09", "description": "파일 사용현황 조회 결과", "storageVisible": false}'::jsonb, '파일 사용현황 listFileUsageChecks REQ-003 REQ-040', 38) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listExcelTemplates', 'seed-001', '{"id": "listExcelTemplates-001", "title": "업로드 양식 관리", "canonicalIds": ["REQ-004", "REQ-041"], "status": "ACTIVE", "role": "R01-R09", "description": "업로드 양식 관리 조회 결과", "storageVisible": null}'::jsonb, '업로드 양식 관리 listExcelTemplates REQ-004 REQ-041', 39) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listExcelUploads', 'seed-001', '{"uploadId": "55555555-5555-5555-5555-555555555555", "totalRows": 10, "validRows": 9, "errorRows": 1, "savedRows": 0, "status": "REJECTED_WITH_ERRORS", "requestId": "seed-request"}'::jsonb, '업로드 이력 listExcelUploads REQ-006 REQ-043', 41) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listExcelUploadErrors', 'seed-001', '{"id": "listExcelUploadErrors-001", "title": "업로드 오류 관리", "canonicalIds": ["REQ-007", "REQ-044"], "status": "ACTIVE", "role": "R01-R09", "description": "업로드 오류 관리 조회 결과", "storageVisible": null}'::jsonb, '업로드 오류 관리 listExcelUploadErrors REQ-007 REQ-044', 42) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listPrivacyFieldPolicies', 'seed-001', '{"id": "listPrivacyFieldPolicies-001", "title": "개인정보 항목 관리", "canonicalIds": ["REQ-009", "REQ-046"], "status": "ACTIVE", "role": "R01-R09", "description": "개인정보 항목 관리 조회 결과", "storageVisible": null}'::jsonb, '개인정보 항목 관리 listPrivacyFieldPolicies REQ-009 REQ-046', 46) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listPrivacyPermissions', 'seed-001', '{"id": "listPrivacyPermissions-001", "title": "개인정보 조회권한", "canonicalIds": ["REQ-010", "REQ-047"], "status": "ACTIVE", "role": "R01-R09", "description": "개인정보 조회권한 조회 결과", "storageVisible": null}'::jsonb, '개인정보 조회권한 listPrivacyPermissions REQ-010 REQ-047', 47) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listPrivacyAccessLogs', 'seed-001', '{"id": "listPrivacyAccessLogs-001", "title": "개인정보 처리이력", "canonicalIds": ["REQ-011", "REQ-048"], "status": "ACTIVE", "role": "R01-R09", "description": "개인정보 처리이력 조회 결과", "storageVisible": null}'::jsonb, '개인정보 처리이력 listPrivacyAccessLogs REQ-011 REQ-048', 48) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listActiveSessions', 'seed-001', '{"id": "listActiveSessions-001", "title": "접속현황 조회", "canonicalIds": ["REQ-012", "REQ-049"], "status": "ACTIVE", "role": "R01-R09", "description": "접속현황 조회 조회 결과", "storageVisible": null}'::jsonb, '접속현황 조회 listActiveSessions REQ-012 REQ-049', 49) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listSessionTerminations', 'seed-001', '{"id": "listSessionTerminations-001", "title": "로그아웃·만료 이력", "canonicalIds": ["REQ-013", "REQ-050"], "status": "ACTIVE", "role": "R01-R09", "description": "로그아웃·만료 이력 조회 결과", "storageVisible": null}'::jsonb, '로그아웃·만료 이력 listSessionTerminations REQ-013 REQ-050', 50) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listBusinessAuditLogs', 'seed-001', '{"id": "listBusinessAuditLogs-001", "title": "업무처리 로그", "canonicalIds": ["REQ-014", "REQ-051"], "status": "ACTIVE", "role": "R01-R09", "description": "업무처리 로그 조회 결과", "storageVisible": null}'::jsonb, '업무처리 로그 listBusinessAuditLogs REQ-014 REQ-051', 51) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listSensitiveAccessLogs', 'seed-001', '{"id": "listSensitiveAccessLogs-001", "title": "중요정보 조회 로그", "canonicalIds": ["REQ-015", "REQ-052"], "status": "ACTIVE", "role": "R01-R09", "description": "중요정보 조회 로그 조회 결과", "storageVisible": null}'::jsonb, '중요정보 조회 로그 listSensitiveAccessLogs REQ-015 REQ-052', 52) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listAuthorityChangeLogs', 'seed-001', '{"id": "listAuthorityChangeLogs-001", "title": "권한변경 로그", "canonicalIds": ["REQ-016", "REQ-053"], "status": "ACTIVE", "role": "R01-R09", "description": "권한변경 로그 조회 결과", "storageVisible": null}'::jsonb, '권한변경 로그 listAuthorityChangeLogs REQ-016 REQ-053', 53) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('listBatchDefinitions', 'seed-001', '{"id": "listBatchDefinitions-001", "title": "배치 정의 관리", "canonicalIds": ["REQ-017", "REQ-054"], "status": "ACTIVE", "role": "R01-R09", "description": "배치 정의 관리 조회 결과", "storageVisible": null}'::jsonb, '배치 정의 관리 listBatchDefinitions REQ-017 REQ-054', 54) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

INSERT INTO api_records(operation_id, record_key, payload, searchable_text, display_order) VALUES ('getBatchExecutionResult', 'seed-001', '{"executionId": "66666666-6666-6666-6666-666666666666", "batchId": "COMMON-SYNC", "status": "SUCCEEDED", "successCount": 3, "failureCount": 0, "excludedCount": 0}'::jsonb, '배치 결과 조회 getBatchExecutionResult REQ-019 REQ-056', 56) ON CONFLICT (operation_id, record_key) DO UPDATE SET payload=EXCLUDED.payload, searchable_text=EXCLUDED.searchable_text;

UPDATE api_records
SET payload = '{"decisionStatus":"clarification_required","executionModel":"imperative","persistenceTechnology":"mybatis","accessMode":"blocking","buildReady":false,"qualityGates":["backend/frontend/database/infra generated","OpenAPI envelope tests authored","runtime verification deferred by codegen instruction"]}'::jsonb,
    searchable_text = '품질 상태 clarification_required imperative mybatis blocking buildReady false REQ-033 REQ-036'
WHERE operation_id = 'getQualityGateStatus' AND record_key = 'seed-001';
