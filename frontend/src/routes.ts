export type AppRoute = {
  path: string;
  title: string;
  group: string;
  operationId: string;
  role: "public" | "authorized" | "R09";
};

export const appRoutes: AppRoute[] = [
  {
    path: "/admin/users",
    title: "사용자 관리",
    group: "시스템 관리",
    operationId: "searchUsers",
    role: "R09",
  },
  {
    path: "/admin/organizations",
    title: "조직 관리",
    group: "시스템 관리",
    operationId: "searchOrganizations",
    role: "R09",
  },
  {
    path: "/admin/appointments",
    title: "보직 관리",
    group: "시스템 관리",
    operationId: "searchAppointments",
    role: "R09",
  },
  {
    path: "/admin/roles",
    title: "역할 관리",
    group: "시스템 관리",
    operationId: "searchRoles",
    role: "R09",
  },
  {
    path: "/admin/user-roles",
    title: "사용자 역할 관리",
    group: "시스템 관리",
    operationId: "searchUserRoles",
    role: "R09",
  },
  {
    path: "/admin/permissions",
    title: "메뉴·기능 권한 관리",
    group: "시스템 관리",
    operationId: "searchPermissions",
    role: "R09",
  },
  {
    path: "/admin/menus",
    title: "메뉴 관리",
    group: "시스템 관리",
    operationId: "searchMenus",
    role: "R09",
  },
  {
    path: "/admin/code-groups",
    title: "코드그룹 관리",
    group: "시스템 관리",
    operationId: "searchCodeGroups",
    role: "R09",
  },
  {
    path: "/admin/code-details",
    title: "상세코드 관리",
    group: "시스템 관리",
    operationId: "searchCodeDetails",
    role: "R09",
  },
  {
    path: "/admin/settings",
    title: "공통 환경설정",
    group: "시스템 관리",
    operationId: "searchSettings",
    role: "R09",
  },
  {
    path: "/admin/base-years",
    title: "기준연도 관리",
    group: "시스템 관리",
    operationId: "searchBaseYears",
    role: "R09",
  },
  {
    path: "/admin/file-policies",
    title: "파일정책 관리",
    group: "시스템 관리",
    operationId: "searchFilePolicies",
    role: "R09",
  },
  {
    path: "/files/attachments",
    title: "첨부파일 관리",
    group: "파일·데이터 관리",
    operationId: "searchAttachments",
    role: "authorized",
  },
  {
    path: "/excel/templates",
    title: "업로드 양식 관리",
    group: "파일·데이터 관리",
    operationId: "searchExcelTemplates",
    role: "authorized",
  },
  {
    path: "/excel/uploads",
    title: "엑셀 업로드",
    group: "파일·데이터 관리",
    operationId: "uploadExcel",
    role: "authorized",
  },
  {
    path: "/excel/downloads",
    title: "엑셀 다운로드",
    group: "파일·데이터 관리",
    operationId: "createExcelDownload",
    role: "authorized",
  },
  {
    path: "/security/privacy-policies",
    title: "개인정보 관리",
    group: "보안·감사 관리",
    operationId: "searchPrivacyPolicies",
    role: "R09",
  },
  {
    path: "/security/sessions",
    title: "접속현황 관리",
    group: "보안·감사 관리",
    operationId: "searchActiveSessions",
    role: "R09",
  },
  {
    path: "/security/audit-logs",
    title: "감사 로그 관리",
    group: "보안·감사 관리",
    operationId: "searchAuditLogs",
    role: "R09",
  },
  {
    path: "/operations/batch-definitions",
    title: "배치 정의 관리",
    group: "시스템 운영 관리",
    operationId: "searchBatchDefinitions",
    role: "R09",
  },
  {
    path: "/operations/batch-runs",
    title: "배치 실행 관리",
    group: "시스템 운영 관리",
    operationId: "searchBatchRuns",
    role: "R09",
  },
  {
    path: "/operations/batch-results",
    title: "배치 결과 조회",
    group: "시스템 운영 관리",
    operationId: "getBatchRunResult",
    role: "R09",
  },
];
