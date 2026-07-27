CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS organization (
  org_code varchar(20) PRIMARY KEY,
  parent_org_code varchar(20) REFERENCES organization(org_code),
  org_name varchar(100) NOT NULL,
  org_type varchar(30) NOT NULL,
  effective_from date NOT NULL,
  effective_to date,
  active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE organization IS '대학·대학원·단과대학·학과·부서의 계층과 적용기간을 보존하는 조직 기준정보.';
COMMENT ON COLUMN organization.org_type IS 'UNIVERSITY:대학|GRADUATE:대학원|COLLEGE:단과대학|DEPARTMENT:학과|OFFICE:부서';

CREATE TABLE IF NOT EXISTS korus_faculty_snapshot (
  faculty_id varchar(20) PRIMARY KEY,
  name varchar(100) NOT NULL,
  org_code varchar(20) REFERENCES organization(org_code),
  rank_name varchar(60),
  employment_status varchar(30) NOT NULL,
  position_name varchar(80),
  retired_at date,
  last_synced_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE korus_faculty_snapshot IS 'KORUS 교원 원천 조회 전용 Mock 스냅샷. 내부 시스템은 원천 인사·조직 값을 직접 수정하지 않는다.';
COMMENT ON COLUMN korus_faculty_snapshot.employment_status IS 'ACTIVE:재직|LEAVE:휴직|RETIRED:퇴직';

CREATE TABLE IF NOT EXISTS user_account (
  user_id varchar(40) PRIMARY KEY,
  faculty_id varchar(20) REFERENCES korus_faculty_snapshot(faculty_id),
  password_hash varchar(255) NOT NULL,
  enabled boolean NOT NULL DEFAULT true,
  role_codes varchar(120) NOT NULL DEFAULT 'R09',
  deleted_at timestamptz,
  delete_reason varchar(300),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE user_account IS '내부 시스템 계정의 사용여부와 업무 역할을 관리하는 테이블. KORUS 원천정보는 FK로만 참조한다.';

CREATE TABLE IF NOT EXISTS appointment (
  appointment_id bigserial PRIMARY KEY,
  user_id varchar(40) NOT NULL REFERENCES user_account(user_id),
  org_code varchar(20) NOT NULL REFERENCES organization(org_code),
  appointment_code varchar(40) NOT NULL,
  effective_from date NOT NULL,
  effective_to date,
  status varchar(30) NOT NULL DEFAULT 'ACTIVE',
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE appointment IS '학과장 등 보직의 사용자·조직·유효기간을 보존하는 테이블.';
COMMENT ON COLUMN appointment.status IS 'ACTIVE:유효|EXPIRED:만료|REVOKED:회수';

CREATE TABLE IF NOT EXISTS role (
  role_code varchar(10) PRIMARY KEY,
  role_name varchar(100) NOT NULL,
  purpose varchar(500),
  grant_criteria varchar(500),
  data_scope varchar(30) NOT NULL,
  active boolean NOT NULL DEFAULT true,
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT role_code_ck CHECK (role_code IN ('R01','R02','R03','R04','R05','R06','R07','R08','R09')),
  CONSTRAINT role_data_scope_ck CHECK (data_scope IN ('SELF','DEPARTMENT','COLLEGE','BUSINESS','ALL'))
);
COMMENT ON TABLE role IS 'R01~R09 역할의 목적, 부여 기준, 데이터 범위 기본값을 관리하는 기준 테이블.';
COMMENT ON COLUMN role.data_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|BUSINESS:담당업무|ALL:전체';

CREATE TABLE IF NOT EXISTS user_role_assignment (
  assignment_id bigserial PRIMARY KEY,
  user_id varchar(40) NOT NULL REFERENCES user_account(user_id),
  role_code varchar(10) NOT NULL REFERENCES role(role_code),
  approved_by varchar(40) NOT NULL,
  valid_from date NOT NULL,
  valid_to date,
  status varchar(30) NOT NULL DEFAULT 'ACTIVE',
  ended_at timestamptz,
  revoke_reason varchar(300),
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE user_role_assignment IS '사용자에게 부여된 수동·보직 기반 역할과 승인자, 유효기간, 회수 이력을 저장한다.';
COMMENT ON COLUMN user_role_assignment.status IS 'ACTIVE:활성|REVOKED:회수|EXPIRED:만료';

CREATE TABLE IF NOT EXISTS menu (
  menu_id varchar(40) PRIMARY KEY,
  parent_menu_id varchar(40) REFERENCES menu(menu_id),
  menu_name varchar(100) NOT NULL,
  screen_id varchar(80),
  url varchar(200) UNIQUE,
  icon varchar(60),
  business_area varchar(60) NOT NULL,
  display_order integer NOT NULL DEFAULT 100,
  active boolean NOT NULL DEFAULT true,
  visible_from date,
  visible_to date
);
COMMENT ON TABLE menu IS '대·중·소 메뉴의 부모-자식 관계, 화면 URL, 표시순서, 사용여부를 관리한다.';

CREATE TABLE IF NOT EXISTS permission_policy (
  policy_id bigserial PRIMARY KEY,
  role_code varchar(10) NOT NULL REFERENCES role(role_code),
  menu_id varchar(40) NOT NULL REFERENCES menu(menu_id),
  can_read boolean NOT NULL DEFAULT false,
  can_create boolean NOT NULL DEFAULT false,
  can_update boolean NOT NULL DEFAULT false,
  can_delete boolean NOT NULL DEFAULT false,
  can_excel boolean NOT NULL DEFAULT false,
  active boolean NOT NULL DEFAULT true,
  UNIQUE(role_code, menu_id)
);
COMMENT ON TABLE permission_policy IS '역할별 화면 접근권한과 조회·등록·수정·삭제·엑셀 기능권한을 저장하고 서버 접근통제에 사용한다.';

CREATE TABLE IF NOT EXISTS code_group (
  group_id varchar(40) PRIMARY KEY,
  group_name varchar(100) NOT NULL,
  description varchar(500),
  owner_department varchar(100) NOT NULL,
  active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE code_group IS '평가영역·처리상태·인증구분 등 공통코드 묶음의 소유 부서와 설명을 관리한다.';

CREATE TABLE IF NOT EXISTS code_detail (
  code_id bigserial PRIMARY KEY,
  group_id varchar(40) NOT NULL REFERENCES code_group(group_id),
  code_value varchar(60) NOT NULL,
  code_name varchar(100) NOT NULL,
  parent_code_value varchar(60),
  sort_order integer NOT NULL DEFAULT 100,
  extra_attributes jsonb NOT NULL DEFAULT '{}'::jsonb,
  active boolean NOT NULL DEFAULT true,
  effective_from date NOT NULL,
  effective_to date,
  UNIQUE(group_id, code_value)
);
COMMENT ON TABLE code_detail IS '코드그룹별 상세코드의 표시명, 정렬순서, 추가속성, 사용여부와 적용기간을 관리한다.';
COMMENT ON COLUMN code_detail.parent_code_value IS 'code_detail.code_value 참조 의도 (동일 group_id 내 상위코드, FK 미선언)';

CREATE TABLE IF NOT EXISTS system_setting (
  setting_key varchar(80) PRIMARY KEY,
  setting_value varchar(500) NOT NULL,
  setting_type varchar(30) NOT NULL,
  description varchar(500),
  active boolean NOT NULL DEFAULT true,
  updated_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE system_setting IS '페이지 크기, 대량조회 기준, 장시간작업 안내 등 공통 운영 설정을 관리한다.';
COMMENT ON COLUMN system_setting.setting_type IS 'STRING:문자|NUMBER:숫자|BOOLEAN:불리언|JSON:JSON';

CREATE TABLE IF NOT EXISTS base_year (
  year integer PRIMARY KEY,
  default_search_year boolean NOT NULL DEFAULT false,
  current_year boolean NOT NULL DEFAULT false,
  copy_status varchar(30) NOT NULL DEFAULT 'READY',
  active boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE base_year IS '기준연도와 기본 조회연도, 현재 연도, 기준정보 복사 상태를 관리한다.';
COMMENT ON COLUMN base_year.copy_status IS 'READY:준비|COPIED:복사됨|INITIALIZED:초기화|FAILED:실패';

CREATE TABLE IF NOT EXISTS file_policy (
  business_code varchar(40) PRIMARY KEY,
  max_size_mb integer NOT NULL,
  max_file_count integer NOT NULL,
  allowed_extensions varchar(300) NOT NULL,
  malware_scan_required boolean NOT NULL DEFAULT true,
  active boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE file_policy IS '업무별 첨부파일 확장자, 용량, 개수, 악성코드 검사 정책을 관리한다.';

CREATE TABLE IF NOT EXISTS attachment_file (
  file_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  business_code varchar(40) NOT NULL REFERENCES file_policy(business_code),
  business_key varchar(100) NOT NULL,
  original_name varchar(255) NOT NULL,
  content_type varchar(120) NOT NULL,
  file_size bigint NOT NULL,
  storage_key varchar(300) NOT NULL,
  scan_status varchar(30) NOT NULL,
  status varchar(30) NOT NULL DEFAULT 'ACTIVE',
  delete_reason varchar(300),
  deleted_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE attachment_file IS '첨부파일 원본명, 저장키, 악성검사 결과, 논리삭제 상태를 저장한다.';
COMMENT ON COLUMN attachment_file.business_key IS '업무 모듈 데이터 PK 참조 의도 (FK 미선언)';
COMMENT ON COLUMN attachment_file.scan_status IS 'PENDING:대기|CLEAN:정상|INFECTED:감염|FAILED:실패|TIMEOUT:시간초과';
COMMENT ON COLUMN attachment_file.status IS 'ACTIVE:활성|DELETED:삭제|REJECTED:차단';

CREATE TABLE IF NOT EXISTS excel_template (
  template_id bigserial PRIMARY KEY,
  template_code varchar(60) NOT NULL,
  template_name varchar(120) NOT NULL,
  version_no integer NOT NULL,
  required_columns varchar(1000) NOT NULL,
  effective_from date NOT NULL,
  active boolean NOT NULL DEFAULT true,
  UNIQUE(template_code, version_no)
);
COMMENT ON TABLE excel_template IS 'Excel 업로드 양식의 버전, 필수 열, 시행일을 관리한다.';

CREATE TABLE IF NOT EXISTS excel_upload_job (
  upload_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  template_code varchar(60) NOT NULL,
  original_name varchar(255) NOT NULL,
  status varchar(30) NOT NULL,
  total_rows integer NOT NULL DEFAULT 0,
  error_rows integer NOT NULL DEFAULT 0,
  error_summary varchar(1000),
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE excel_upload_job IS 'Excel 업로드 검증 Job과 오류 행 수, 전체 반영 차단 결과를 저장한다.';
COMMENT ON COLUMN excel_upload_job.template_code IS 'excel_template.template_code 참조 의도 (버전 선택 전 FK 미선언)';
COMMENT ON COLUMN excel_upload_job.status IS 'UPLOADED:업로드|VALIDATED:검증완료|REJECTED:반려|APPLIED:반영';

CREATE TABLE IF NOT EXISTS excel_download_job (
  download_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  download_type varchar(60) NOT NULL,
  status varchar(30) NOT NULL,
  file_name varchar(255) NOT NULL,
  criteria_json jsonb NOT NULL DEFAULT '{}'::jsonb,
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE excel_download_job IS 'Excel/PDF 다운로드 생성 요청, 조회조건, 결과 파일명을 저장한다.';
COMMENT ON COLUMN excel_download_job.criteria_json IS 'CommonService.createExcelDownload 요청 시 애플리케이션에서 갱신';
COMMENT ON COLUMN excel_download_job.status IS 'CREATED:생성|FAILED:실패|EXPIRED:만료';

CREATE TABLE IF NOT EXISTS privacy_policy (
  field_key varchar(100) PRIMARY KEY,
  privacy_grade varchar(30) NOT NULL,
  masking_rule varchar(200) NOT NULL,
  encryption_required boolean NOT NULL DEFAULT false,
  audit_required boolean NOT NULL DEFAULT true,
  active boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE privacy_policy IS '필드별 개인정보 등급, 마스킹, 암호화, 감사 필요 여부를 관리한다.';
COMMENT ON COLUMN privacy_policy.privacy_grade IS 'PUBLIC:일반|PERSONAL:개인정보|SENSITIVE:민감|SECRET:비밀';

CREATE TABLE IF NOT EXISTS access_session (
  session_id varchar(128) PRIMARY KEY,
  user_id varchar(40) NOT NULL REFERENCES user_account(user_id),
  status varchar(30) NOT NULL,
  login_at timestamptz NOT NULL DEFAULT now(),
  terminated_at timestamptz,
  termination_reason varchar(300)
);
COMMENT ON TABLE access_session IS '로그인 세션의 활성·종료 상태와 강제종료 사유 이력을 저장한다.';
COMMENT ON COLUMN access_session.status IS 'ACTIVE:활성|TERMINATED:종료|EXPIRED:만료';

CREATE TABLE IF NOT EXISTS audit_log (
  audit_id bigserial PRIMARY KEY,
  actor_id varchar(40) NOT NULL,
  action_type varchar(100) NOT NULL,
  target_type varchar(100) NOT NULL,
  target_id varchar(120) NOT NULL,
  before_json jsonb NOT NULL DEFAULT '{}'::jsonb,
  after_json jsonb NOT NULL DEFAULT '{}'::jsonb,
  reason varchar(300),
  request_id varchar(80) NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE audit_log IS '개인정보·권한·중요정보 조회와 등록·수정·삭제 처리의 변경 전후를 append-only로 보존한다.';
COMMENT ON COLUMN audit_log.actor_id IS 'user_account.user_id 참조 의도 (감사 append-only 보존을 위해 FK 미선언)';
COMMENT ON COLUMN audit_log.before_json IS 'CommonService.audit 요청 시 애플리케이션에서 갱신';
COMMENT ON COLUMN audit_log.after_json IS 'CommonService.audit 요청 시 애플리케이션에서 갱신';

CREATE TABLE IF NOT EXISTS batch_definition (
  batch_id varchar(80) PRIMARY KEY,
  batch_name varchar(120) NOT NULL,
  cron_expression varchar(120),
  enabled boolean NOT NULL DEFAULT false,
  description varchar(500)
);
COMMENT ON TABLE batch_definition IS '공통 배치 Job 정의, 스케줄 표현식, 사용여부를 관리한다.';

CREATE TABLE IF NOT EXISTS batch_run (
  run_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  batch_id varchar(80) NOT NULL REFERENCES batch_definition(batch_id),
  status varchar(30) NOT NULL,
  started_at timestamptz NOT NULL DEFAULT now(),
  ended_at timestamptz,
  result_summary varchar(1000),
  original_run_id uuid REFERENCES batch_run(run_id)
);
COMMENT ON TABLE batch_run IS '배치 실행의 상태 전이, 결과 요약, 중지·재실행 원실행ID를 보존한다.';
COMMENT ON COLUMN batch_run.status IS 'RUNNING:실행중|SUCCESS:성공|FAILED:실패|STOPPED:중지|RETRYING:재실행';

CREATE INDEX IF NOT EXISTS idx_korus_faculty_snapshot_org ON korus_faculty_snapshot(org_code);
CREATE INDEX IF NOT EXISTS idx_user_account_faculty ON user_account(faculty_id);
CREATE INDEX IF NOT EXISTS idx_appointment_user ON appointment(user_id);
CREATE INDEX IF NOT EXISTS idx_user_role_assignment_user ON user_role_assignment(user_id);
CREATE INDEX IF NOT EXISTS idx_permission_policy_role ON permission_policy(role_code);
CREATE INDEX IF NOT EXISTS idx_code_detail_group ON code_detail(group_id);
CREATE INDEX IF NOT EXISTS idx_attachment_business ON attachment_file(business_code, business_key);
CREATE INDEX IF NOT EXISTS idx_audit_log_target ON audit_log(target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_batch_run_batch ON batch_run(batch_id);

INSERT INTO organization(org_code, parent_org_code, org_name, org_type, effective_from, active)
VALUES ('KNUE', NULL, '한국교원대학교', 'UNIVERSITY', DATE '2026-01-01', true)
ON CONFLICT (org_code) DO NOTHING;

INSERT INTO korus_faculty_snapshot(faculty_id, name, org_code, rank_name, employment_status, position_name)
VALUES ('F000001', '시스템관리자', 'KNUE', '관리자', 'ACTIVE', '시스템관리')
ON CONFLICT (faculty_id) DO NOTHING;

INSERT INTO role(role_code, role_name, purpose, grant_criteria, data_scope, active) VALUES
('R01','교원','본인 업적 공통 조회','KORUS 재직 교원','SELF',true),
('R02','학과담당자','학과 단위 공통 조회','학과 보직 또는 담당자 지정','DEPARTMENT',true),
('R03','단과대학담당자','단과대학 단위 공통 조회','단과대학 담당자 지정','COLLEGE',true),
('R04','업무담당자','담당 업무영역 공통 처리','업무조직 담당자 지정','BUSINESS',true),
('R05','평가관리자','평가 공통 운영 보조','평가 운영 승인','BUSINESS',true),
('R06','감사담당자','감사 로그 조회','감사 업무 승인','ALL',true),
('R07','파일관리자','파일·Excel 운영','파일 운영 승인','BUSINESS',true),
('R08','배치운영자','배치 실행 관리','운영 업무 승인','BUSINESS',true),
('R09','시스템관리자','전체 공통기능 관리','최고 관리자 승인','ALL',true)
ON CONFLICT (role_code) DO NOTHING;

INSERT INTO user_account(user_id, faculty_id, password_hash, enabled, role_codes)
VALUES ('admin', 'F000001', 'SET_BY_ADMIN_AFTER_DEPLOYMENT', false, 'R09')
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO code_group(group_id, group_name, description, owner_department, active)
VALUES ('COMMON_STATUS','공통상태','공통 사용 상태 코드','시스템관리팀',true)
ON CONFLICT (group_id) DO NOTHING;

INSERT INTO code_detail(group_id, code_value, code_name, sort_order, active, effective_from)
VALUES ('COMMON_STATUS','ACTIVE','활성',10,true,DATE '2026-01-01'), ('COMMON_STATUS','INACTIVE','비활성',20,true,DATE '2026-01-01')
ON CONFLICT (group_id, code_value) DO NOTHING;

INSERT INTO system_setting(setting_key, setting_value, setting_type, description, active)
VALUES ('DEFAULT_PAGE_SIZE','20','NUMBER','목록 기본 페이지 크기',true)
ON CONFLICT (setting_key) DO NOTHING;

INSERT INTO base_year(year, default_search_year, current_year, copy_status, active)
VALUES (2026,true,true,'READY',true)
ON CONFLICT (year) DO NOTHING;

INSERT INTO file_policy(business_code, max_size_mb, max_file_count, allowed_extensions, malware_scan_required, active)
VALUES ('COMMON',20,5,'pdf,xlsx,docx,png,jpg',true,true)
ON CONFLICT (business_code) DO NOTHING;

INSERT INTO batch_definition(batch_id, batch_name, cron_expression, enabled, description)
VALUES ('KORUS_SNAPSHOT_SYNC','KORUS Mock 스냅샷 동기화','0 0 * * *',false,'조회 전용 Mock 스냅샷 갱신 경계')
ON CONFLICT (batch_id) DO NOTHING;
