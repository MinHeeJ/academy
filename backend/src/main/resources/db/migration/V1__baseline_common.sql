CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS app_users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_no VARCHAR(30) NOT NULL UNIQUE,
    login_id VARCHAR(80) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    department_name VARCHAR(160) NOT NULL,
    position_name VARCHAR(80) NOT NULL,
    employment_status VARCHAR(30) NOT NULL,
    system_enabled BOOLEAN NOT NULL DEFAULT true,
    retired_on DATE,
    last_synced_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    deleted BOOLEAN NOT NULL DEFAULT false,
    delete_reason TEXT
);

CREATE TABLE IF NOT EXISTS roles (
    role_code VARCHAR(3) PRIMARY KEY,
    role_name VARCHAR(100) NOT NULL,
    purpose TEXT NOT NULL,
    default_scope VARCHAR(30) NOT NULL,
    grant_policy TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_role_assignments (
    assignment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_users(user_id),
    role_code VARCHAR(3) NOT NULL REFERENCES roles(role_code),
    grant_type VARCHAR(30) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    approver_id UUID REFERENCES app_users(user_id),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    UNIQUE (user_id, role_code, valid_from)
);

CREATE TABLE IF NOT EXISTS sessions (
    session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_users(user_id),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS common_records (
    record_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    resource_type VARCHAR(80) NOT NULL,
    business_key VARCHAR(120) NOT NULL,
    title VARCHAR(200) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    effective_from DATE,
    effective_to DATE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    version_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(80) NOT NULL DEFAULT 'system',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(80) NOT NULL DEFAULT 'system',
    deleted BOOLEAN NOT NULL DEFAULT false,
    delete_reason TEXT,
    UNIQUE (resource_type, business_key)
);

CREATE TABLE IF NOT EXISTS audit_events (
    audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id VARCHAR(80) NOT NULL,
    actor_login_id VARCHAR(80) NOT NULL,
    action VARCHAR(120) NOT NULL,
    target_type VARCHAR(80) NOT NULL,
    target_id VARCHAR(160) NOT NULL,
    result VARCHAR(40) NOT NULL,
    detail JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_app_users_keyword ON app_users (employee_no, full_name, department_name);
CREATE INDEX IF NOT EXISTS idx_user_role_assignments_user ON user_role_assignments (user_id);
CREATE INDEX IF NOT EXISTS idx_common_records_resource ON common_records (resource_type, deleted, sort_order);
CREATE INDEX IF NOT EXISTS idx_common_records_payload ON common_records USING gin (payload);
CREATE INDEX IF NOT EXISTS idx_audit_events_request ON audit_events (request_id);

COMMENT ON TABLE app_users IS 'KORUS 인사 스냅샷과 분리된 교수업적평가시스템 내부 사용자 계정.';
COMMENT ON TABLE roles IS 'R01~R09 업무 역할 정의와 기본 데이터 범위.';
COMMENT ON TABLE user_role_assignments IS '사용자별 역할 부여, 회수, 유효기간 이력.';
COMMENT ON TABLE sessions IS '로컬 세션 인증 토큰과 만료 시각.';
COMMENT ON TABLE common_records IS '메뉴, 코드, 평가기준, 기간, 상태 등 공통 기준정보의 auditable 저장소.';
COMMENT ON TABLE audit_events IS '요청 식별자별 변경 및 개인정보 조회 감사 이벤트.';

COMMENT ON COLUMN app_users.employment_status IS 'ACTIVE:재직|LEAVE:휴직|RETIRED:퇴직';
COMMENT ON COLUMN user_role_assignments.grant_type IS 'APPOINTMENT:보직기반|MANUAL:수동';
COMMENT ON COLUMN user_role_assignments.status IS 'ACTIVE:유효|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN roles.default_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|WORK_AREA:담당업무|ALL:전체';
COMMENT ON COLUMN common_records.status IS 'ACTIVE:사용|INACTIVE:미사용|EXPIRED:만료|REVOKED:회수';
COMMENT ON COLUMN common_records.version_status IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기';
COMMENT ON COLUMN audit_events.result IS 'SUCCESS:성공|DENIED:거부|FAILED:실패';
COMMENT ON COLUMN user_role_assignments.approver_id IS 'app_users.user_id 승인자 참조';
COMMENT ON COLUMN common_records.payload IS 'CommonRecordService 저장 시 화면별 세부 필드 JSON을 갱신';

INSERT INTO roles (role_code, role_name, purpose, default_scope, grant_policy)
VALUES
('R01', '교원', '본인 업적 입력·수정, 자체평가·지원금 신청, 본인 결과 조회.', 'SELF', '재직 교원 기본 부여'),
('R02', '학과장', '소속 학과 교원 실적 확인·미승인·의견 등록.', 'DEPARTMENT', '보직 발령 기준 부여'),
('R03', '단과대학(원) 행정실', '기간·수정권한·평가결과·최종평가 처리.', 'COLLEGE', '행정 담당자 지정'),
('R04', '교수지원과', '기준정보·평가대상자·업적 인증 관리.', 'ALL', '업무 담당자 지정'),
('R05', '산학협력단', '연구비·간접비·지식재산 자료 생성·확인.', 'WORK_AREA', '산학협력단 담당자 지정'),
('R06', '입학인재관리과', '취업률 점수·자료 관리.', 'WORK_AREA', '부서 담당자 지정'),
('R07', '실적부서', '담당 실적 Excel 일괄 업로드.', 'WORK_AREA', '실적 부서 담당자 지정'),
('R08', '점수산출 감사자', '산출과정·근거 조회.', 'ALL', '감사 권한 승인 후 부여'),
('R09', '시스템관리자', '사용자·조직·메뉴·권한·코드·연계·로그 관리.', 'ALL', '시스템 운영자 지정')
ON CONFLICT (role_code) DO NOTHING;

INSERT INTO app_users (employee_no, login_id, password_hash, full_name, department_name, position_name, employment_status, system_enabled)
VALUES
('A0001', 'admin', '$argon2id$v=19$m=4096,t=3,p=1$Y21zLXNlZWQ$4n3NqKJ0kgG1bI1z4rChIbGWBIWp/odRBo58Md4jZ8I', '시스템관리자', '교수지원과', '관리자', 'ACTIVE', true),
('P1001', 'professor', '$argon2id$v=19$m=4096,t=3,p=1$Y21zLXNlZWQ$4n3NqKJ0kgG1bI1z4rChIbGWBIWp/odRBo58Md4jZ8I', '김교원', '컴퓨터교육과', '교수', 'ACTIVE', true)
ON CONFLICT (employee_no) DO NOTHING;

INSERT INTO user_role_assignments (user_id, role_code, grant_type, valid_from, status, approver_id)
SELECT u.user_id, 'R09', 'MANUAL', DATE '2026-01-01', 'ACTIVE', u.user_id
FROM app_users u WHERE u.login_id = 'admin'
ON CONFLICT DO NOTHING;

INSERT INTO user_role_assignments (user_id, role_code, grant_type, valid_from, status, approver_id)
SELECT u.user_id, 'R01', 'MANUAL', DATE '2026-01-01', 'ACTIVE', (SELECT user_id FROM app_users WHERE login_id = 'admin')
FROM app_users u WHERE u.login_id = 'professor'
ON CONFLICT DO NOTHING;

INSERT INTO common_records (resource_type, business_key, title, status, effective_from, sort_order, payload, version_status)
VALUES
('organizations', 'KNUE', '한국교원대학교', 'ACTIVE', DATE '2026-01-01', 1, '{"organizationCode":"KNUE","organizationType":"대학","parentOrganizationCode":"","changedBy":"system"}', 'CONFIRMED'),
('organizations', 'CSE', '컴퓨터교육과', 'ACTIVE', DATE '2026-01-01', 2, '{"organizationCode":"CSE","organizationType":"학과","parentOrganizationCode":"KNUE","changedBy":"system"}', 'CONFIRMED'),
('appointments', 'DEPT-CHAIR-CSE', '컴퓨터교육과 학과장', 'ACTIVE', DATE '2026-01-01', 1, '{"appointmentCode":"DEPT_CHAIR","employeeNo":"P1001","organizationCode":"CSE","validFrom":"2026-01-01"}', 'CONFIRMED'),
('menu-structure', 'ROOT-ADMIN', '시스템 관리', 'ACTIVE', DATE '2026-01-01', 1, '{"level":1,"url":"/admin/users","icon":"Settings"}', 'CONFIRMED'),
('menu-items', 'SCR-001', '사용자 관리', 'ACTIVE', DATE '2026-01-01', 1, '{"screenId":"SCR-001","url":"/admin/users","businessType":"시스템관리","icon":"Users"}', 'CONFIRMED'),
('code-groups', 'EMPLOYMENT_STATUS', '재직상태', 'ACTIVE', DATE '2026-01-01', 1, '{"department":"교수지원과","description":"교원 재직 상태 코드","codeCount":3}', 'CONFIRMED'),
('codes:EMPLOYMENT_STATUS', 'ACTIVE', '재직', 'ACTIVE', DATE '2026-01-01', 1, '{"codeValue":"ACTIVE","parentCode":"","attributes":""}', 'CONFIRMED'),
('system-settings', 'PAGE_SIZE', '페이지당 조회건수', 'ACTIVE', DATE '2026-01-01', 1, '{"value":"20","unit":"건","minimum":20,"maximum":100}', 'CONFIRMED'),
('base-years', 'CURRENT', '기준연도', 'ACTIVE', DATE '2026-01-01', 1, '{"currentEvaluationYear":2026,"defaultSearchYear":2026,"preparedYears":[2025,2026]}', 'CONFIRMED'),
('evaluation-areas', 'EDU', '교육', 'ACTIVE', DATE '2026-01-01', 1, '{"areaCode":"EDUCATION","periodPolicy":"COMMON"}', 'CONFIRMED'),
('evaluation-items', 'EDU-LECTURE', '강의', 'ACTIVE', DATE '2026-01-01', 1, '{"areaCode":"EDUCATION","itemCode":"LECTURE","scorePolicy":"SUM"}', 'CONFIRMED'),
('evaluation-elements', '2026-LECTURE-HOURS', '강의시간', 'ACTIVE', DATE '2026-01-01', 1, '{"evaluationYear":2026,"itemCode":"LECTURE","elementCode":"LECTURE_HOURS"}', 'CONFIRMED'),
('management-items', 'LECTURE-HOURS-REQ', '강의시간 필수입력', 'ACTIVE', DATE '2026-01-01', 1, '{"elementCode":"LECTURE_HOURS","facultyEditable":true,"required":true,"dataType":"NUMBER"}', 'CONFIRMED'),
('score-rules', 'LECTURE-HOURS-2026', '강의시간 배점', 'ACTIVE', DATE '2026-01-01', 1, '{"managementItem":"LECTURE-HOURS-REQ","score":10,"college":"전체","evaluationYear":2026}', 'DRAFT'),
('allocation-rates', 'SOLE-2026', '단독 참여 배분율', 'ACTIVE', DATE '2026-01-01', 1, '{"participationType":"SOLE","rate":100,"evaluationYear":2026}', 'DRAFT'),
('formula-versions', 'RAW-2026', '원점수 계산식', 'ACTIVE', DATE '2026-01-01', 1, '{"formulaType":"RAW","expression":"score * rate / 100","evaluationYear":2026}', 'DRAFT'),
('evaluation-dates', '2026-EDU', '2026 교육 평가일자', 'ACTIVE', DATE '2026-01-01', 1, '{"evaluationYear":2026,"areaCode":"EDUCATION","evaluationDate":"2026-12-31"}', 'DRAFT'),
('input-periods', '2026-INPUT', '2026 입력기간', 'ACTIVE', DATE '2026-03-01', 1, '{"periodType":"INPUT","startsAt":"2026-03-01T09:00:00","endsAt":"2026-04-30T18:00:00"}', 'DRAFT'),
('modification-periods', '2026-MOD', '2026 수정기간', 'ACTIVE', DATE '2026-05-01', 1, '{"periodType":"MODIFICATION","startsAt":"2026-05-01T09:00:00","endsAt":"2026-05-15T18:00:00"}', 'DRAFT'),
('objection-periods', '2026-OBJ', '2026 이의신청기간', 'ACTIVE', DATE '2026-06-01', 1, '{"periodType":"OBJECTION","startsAt":"2026-06-01T09:00:00","endsAt":"2026-06-10T18:00:00"}', 'DRAFT'),
('result-periods', '2026-RESULT', '2026 결과조회기간', 'ACTIVE', DATE '2026-07-01', 1, '{"periodType":"RESULT_VIEW","startsAt":"2026-07-01T09:00:00","endsAt":"2026-07-31T18:00:00"}', 'DRAFT'),
('chair-confirmation-periods', '2026-CHAIR', '2026 학과장 확인기간', 'ACTIVE', DATE '2026-05-16', 1, '{"periodType":"CHAIR_CONFIRM","startsAt":"2026-05-16T09:00:00","endsAt":"2026-05-31T18:00:00"}', 'DRAFT'),
('exception-periods', '2026-EXC-P1001', '김교원 예외기간', 'ACTIVE', DATE '2026-08-01', 1, '{"periodType":"EXCEPTION","employeeNo":"P1001","startsAt":"2026-08-01T09:00:00","endsAt":"2026-08-03T18:00:00","reason":"보완입력"}', 'DRAFT'),
('status-codes', 'ACHIEVEMENT-DRAFT', '작성중', 'ACTIVE', DATE '2026-01-01', 1, '{"businessType":"ACHIEVEMENT","stateCode":"DRAFT","stateName":"작성중","allowedNextStates":["CONFIRMED","DISCARDED"]}', 'DRAFT'),
('status-codes', 'ACHIEVEMENT-CONFIRMED', '확정', 'ACTIVE', DATE '2026-01-01', 2, '{"businessType":"ACHIEVEMENT","stateCode":"CONFIRMED","stateName":"확정","allowedNextStates":["DRAFT"]}', 'DRAFT'),
('status-codes', 'ACHIEVEMENT-DISCARDED', '폐기', 'ACTIVE', DATE '2026-01-01', 3, '{"businessType":"ACHIEVEMENT","stateCode":"DISCARDED","stateName":"폐기","allowedNextStates":[]}', 'DRAFT'),
('state-transitions', 'DRAFT-CONFIRMED', '작성중에서 확정', 'ACTIVE', DATE '2026-01-01', 1, '{"businessType":"ACHIEVEMENT","fromState":"DRAFT","toState":"CONFIRMED","trigger":"confirm","guard":"R09 권한, 필수 상태코드/전이 검증, 변경사유 필수","reasonRequired":true}', 'DRAFT'),
('state-transitions', 'CONFIRMED-DRAFT', '확정에서 다음 작성본', 'ACTIVE', DATE '2026-01-01', 2, '{"businessType":"ACHIEVEMENT","fromState":"CONFIRMED","toState":"DRAFT","trigger":"create-next-version","guard":"확정 row 직접 수정 금지, 새 version 생성만 허용","reasonRequired":false}', 'DRAFT'),
('state-transitions', 'DRAFT-DISCARDED', '작성중 폐기', 'ACTIVE', DATE '2026-01-01', 3, '{"businessType":"ACHIEVEMENT","fromState":"DRAFT","toState":"DISCARDED","trigger":"discard","guard":"R09 권한과 변경사유 필수","reasonRequired":true}', 'DRAFT')
ON CONFLICT (resource_type, business_key) DO NOTHING;
