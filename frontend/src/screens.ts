export type ScreenId =
  | "admin-users"
  | "admin-organizations"
  | "admin-roles-permissions"
  | "admin-menus"
  | "admin-codes-settings"
  | "files-attachments"
  | "files-excel"
  | "security-privacy"
  | "security-audit"
  | "operations-batches";

export type ScreenDefinition = {
  id: ScreenId;
  route: string;
  title: string;
  apiPath: string;
  roles: string;
  group:
    | "시스템 관리"
    | "파일·데이터 관리"
    | "보안·감사 관리"
    | "시스템 운영 관리";
  description: string;
  sourceId: string;
  categoryColor: string;
  accent: string;
  icon:
    | "users"
    | "folder"
    | "shield"
    | "menu"
    | "database"
    | "upload"
    | "fileSpreadsheet"
    | "lock"
    | "history"
    | "refresh";
  ctaLabel: string;
};

export const screens: ScreenDefinition[] = [
  {
    id: "admin-users",
    route: "/admin/users",
    title: "사용자 관리",
    apiPath: "/api/admin/users",
    roles: "R09",
    group: "시스템 관리",
    description:
      "교번·성명·소속·직급·재직상태·역할·사용여부를 조건으로 조회하고 업무 역할을 관리합니다.",
    sourceId: "CMN-FR-001",
    categoryColor: "bg-[#7b5fe2]",
    accent: "text-[#7b5fe2] bg-[#f0edfc]",
    icon: "users",
    ctaLabel: "사용자 저장",
  },
  {
    id: "admin-organizations",
    route: "/admin/organizations",
    title: "조직 관리",
    apiPath: "/api/admin/organizations",
    roles: "R09",
    group: "시스템 관리",
    description:
      "대학·대학원·학과·부서의 조직 계층과 적용 시작·종료 이력을 관리합니다.",
    sourceId: "CMN-FR-002",
    categoryColor: "bg-[#13a8a8]",
    accent: "text-[#087f7f] bg-[#e7fbfb]",
    icon: "folder",
    ctaLabel: "조직 저장",
  },
  {
    id: "admin-roles-permissions",
    route: "/admin/roles-permissions",
    title: "역할·권한 관리",
    apiPath: "/api/admin/roles",
    roles: "R09",
    group: "시스템 관리",
    description:
      "R01~R09 역할 정의, 데이터 범위, 메뉴·기능 권한 기준을 한 화면에서 점검합니다.",
    sourceId: "CMN-FR-005",
    categoryColor: "bg-[#f59e0b]",
    accent: "text-[#b45309] bg-[#fff7ed]",
    icon: "shield",
    ctaLabel: "권한 저장",
  },
  {
    id: "admin-menus",
    route: "/admin/menus",
    title: "메뉴 관리",
    apiPath: "/api/admin/menus",
    roles: "R09",
    group: "시스템 관리",
    description:
      "대·중·소 메뉴 구조, 화면 URL, 아이콘, 업무구분과 노출기간을 관리합니다.",
    sourceId: "CMN-FR-014",
    categoryColor: "bg-[#3b82f6]",
    accent: "text-[#1d4ed8] bg-[#eff6ff]",
    icon: "menu",
    ctaLabel: "메뉴 저장",
  },
  {
    id: "admin-codes-settings",
    route: "/admin/codes-settings",
    title: "코드·환경설정",
    apiPath: "/api/admin/code-groups",
    roles: "R09",
    group: "시스템 관리",
    description:
      "코드그룹, 상세코드, 세션·페이지·대량조회 기준 등 공통 환경설정을 관리합니다.",
    sourceId: "CMN-FR-016",
    categoryColor: "bg-[#8b5cf6]",
    accent: "text-[#6d28d9] bg-[#f5f3ff]",
    icon: "database",
    ctaLabel: "코드 저장",
  },
  {
    id: "files-attachments",
    route: "/files/attachments",
    title: "첨부파일 관리",
    apiPath: "/api/attachments",
    roles: "R07,R09",
    group: "파일·데이터 관리",
    description:
      "업무자료별 첨부파일 메타, 악성검사 결과, 논리삭제 사유를 확인합니다.",
    sourceId: "CMN-FR-052",
    categoryColor: "bg-[#10b981]",
    accent: "text-[#047857] bg-[#ecfdf5]",
    icon: "upload",
    ctaLabel: "삭제 사유 저장",
  },
  {
    id: "files-excel",
    route: "/files/excel",
    title: "Excel 업로드",
    apiPath: "/api/excel-uploads",
    roles: "R07,R09",
    group: "파일·데이터 관리",
    description:
      "템플릿 다운로드, 파일 업로드, 사전 검증, 결과 확인, 일괄 반영 절차를 제공합니다.",
    sourceId: "CMN-FR-056",
    categoryColor: "bg-[#059669]",
    accent: "text-[#047857] bg-[#ecfdf5]",
    icon: "fileSpreadsheet",
    ctaLabel: "검증 실행",
  },
  {
    id: "security-privacy",
    route: "/security/privacy",
    title: "개인정보 관리",
    apiPath: "/api/privacy-fields",
    roles: "R09",
    group: "보안·감사 관리",
    description:
      "개인정보 등급, 암호화·마스킹·로그 제외 정책과 원문 조회권한을 관리합니다.",
    sourceId: "CMN-FR-071",
    categoryColor: "bg-[#e11d48]",
    accent: "text-[#be123c] bg-[#fff1f2]",
    icon: "lock",
    ctaLabel: "정책 저장",
  },
  {
    id: "security-audit",
    route: "/security/audit",
    title: "감사 로그",
    apiPath: "/api/business-audit-logs",
    roles: "R08,R09",
    group: "보안·감사 관리",
    description:
      "업무처리·중요정보 조회·권한변경 로그를 조건별로 조회하고 이력을 추적합니다.",
    sourceId: "CMN-FR-076",
    categoryColor: "bg-[#ef4444]",
    accent: "text-[#b91c1c] bg-[#fef2f2]",
    icon: "history",
    ctaLabel: "로그 재조회",
  },
  {
    id: "operations-batches",
    route: "/operations/batches",
    title: "배치 운영",
    apiPath: "/api/batch-executions",
    roles: "R09",
    group: "시스템 운영 관리",
    description:
      "배치 정의, 수동 실행·중지·재실행, 처리 결과와 재처리 사유를 운영합니다.",
    sourceId: "CMN-FR-080",
    categoryColor: "bg-[#6366f1]",
    accent: "text-[#4f46e5] bg-[#eef2ff]",
    icon: "refresh",
    ctaLabel: "배치 실행",
  },
];

export const screenById = Object.fromEntries(
  screens.map((screen) => [screen.id, screen]),
) as Record<ScreenId, ScreenDefinition>;
export const defaultRoute = "/admin/users";
