import { useEffect, useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { apiCommand, apiGet, PageResponse } from "../api/client";
import { ConfirmReasonDialog } from "../components/ConfirmReasonDialog";
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PermissionState,
  SuccessToast,
} from "../components/StatePanels";
import { appRoutes } from "../routes";

const commandPathByRoute: Record<
  string,
  {
    path: string;
    method: "POST" | "PUT" | "PATCH" | "DELETE";
    values: Record<string, unknown>;
  }
> = {
  "/admin/users": {
    path: "/api/admin/users/admin",
    method: "PATCH",
    values: { enabled: true, roleCodes: "R09" },
  },
  "/admin/organizations": {
    path: "/api/admin/organizations/EDU",
    method: "PUT",
    values: {
      orgName: "교육학과",
      orgType: "DEPARTMENT",
      effectiveFrom: "2026-01-01",
    },
  },
  "/admin/appointments": {
    path: "/api/admin/appointments",
    method: "POST",
    values: {
      userId: "admin",
      orgCode: "KNUE",
      appointmentCode: "HEAD",
      effectiveFrom: "2026-01-01",
    },
  },
  "/admin/roles": {
    path: "/api/admin/roles/R09",
    method: "PUT",
    values: { dataScope: "ALL", roleName: "시스템관리자" },
  },
  "/admin/user-roles": {
    path: "/api/admin/user-roles",
    method: "POST",
    values: {
      userId: "admin",
      roleCode: "R09",
      approvedBy: "admin",
      validFrom: "2026-01-01",
    },
  },
  "/admin/permissions": {
    path: "/api/admin/permissions",
    method: "PUT",
    values: {
      roleCode: "R09",
      menuId: "ADMIN_USERS",
      canRead: true,
      canCreate: true,
      canUpdate: true,
      canDelete: false,
      canExcel: true,
    },
  },
  "/admin/menus": {
    path: "/api/admin/menus/ADMIN_USERS",
    method: "PUT",
    values: {
      menuName: "사용자 관리",
      url: "/admin/users",
      displayOrder: 10,
      active: true,
    },
  },
  "/admin/code-groups": {
    path: "/api/admin/code-groups",
    method: "POST",
    values: {
      groupId: "STATUS",
      groupName: "상태",
      ownerDepartment: "시스템관리팀",
    },
  },
  "/admin/code-details": {
    path: "/api/admin/code-groups/STATUS/codes/ACTIVE",
    method: "PUT",
    values: { codeName: "활성", effectiveFrom: "2026-01-01", active: true },
  },
  "/admin/settings": {
    path: "/api/admin/settings/DEFAULT_PAGE_SIZE",
    method: "PUT",
    values: { settingValue: "20", settingType: "NUMBER" },
  },
  "/admin/base-years": {
    path: "/api/admin/base-years/2026",
    method: "PUT",
    values: { defaultSearchYear: true, currentYear: true, copyStatus: "READY" },
  },
  "/admin/file-policies": {
    path: "/api/admin/file-policies/COMMON",
    method: "PUT",
    values: {
      maxSizeMb: 20,
      maxFileCount: 5,
      allowedExtensions: "pdf,xlsx",
      malwareScanRequired: true,
    },
  },
  "/files/attachments": {
    path: "/api/files/attachments",
    method: "POST",
    values: {
      businessCode: "COMMON",
      businessKey: "COMMON-1",
      originalName: "증빙.pdf",
      fileSize: 1,
    },
  },
  "/excel/templates": {
    path: "/api/excel/templates",
    method: "POST",
    values: {
      templateCode: "USR",
      templateName: "사용자 업로드",
      versionNo: 1,
      requiredColumns: "userId,name",
      effectiveFrom: "2026-01-01",
    },
  },
  "/excel/uploads": {
    path: "/api/excel/uploads",
    method: "POST",
    values: {
      templateCode: "USR",
      originalName: "users.xlsx",
      totalRows: 1,
      errorRows: 0,
    },
  },
  "/excel/downloads": {
    path: "/api/excel/downloads",
    method: "POST",
    values: {
      downloadType: "AUDIT",
      fileName: "audit.xlsx",
      criteriaJson: "{}",
    },
  },
  "/security/privacy-policies": {
    path: "/api/security/privacy-policies/accountNo",
    method: "PUT",
    values: {
      privacyGrade: "SENSITIVE",
      maskingRule: "last4",
      encryptionRequired: true,
      auditRequired: true,
    },
  },
  "/security/sessions": {
    path: "/api/security/sessions/demo-session/terminate",
    method: "POST",
    values: { reason: "운영자 강제종료" },
  },
  "/operations/batch-definitions": {
    path: "/api/operations/batch-definitions/KORUS_SNAPSHOT_SYNC",
    method: "PUT",
    values: { batchName: "KORUS 동기화", enabled: false },
  },
  "/operations/batch-runs": {
    path: "/api/operations/batch-runs",
    method: "POST",
    values: { batchId: "KORUS_SNAPSHOT_SYNC" },
  },
};

function apiPath(routePath: string) {
  if (routePath === "/admin/code-details")
    return "/api/admin/code-groups/STATUS/codes";
  if (routePath === "/operations/batch-results")
    return "/api/operations/batch-runs/demo/results";
  return `/api${routePath}`;
}

function routeCaption(path: string) {
  if (path.includes("uploads"))
    return "Excel 검증 진행률과 오류 다운로드 상태를 함께 확인합니다.";
  if (path.includes("batch"))
    return "배치 pending/progress/result 흐름을 한 화면에서 추적합니다.";
  if (path.includes("security"))
    return "접근 이력과 감사 추적성을 우선으로 표시합니다.";
  return "검색, 목록, 상세 탭을 한 흐름으로 처리합니다.";
}

function AsyncImpactPanel({ path }: { path: string }) {
  if (!path.includes("uploads") && !path.includes("batch")) return null;
  return (
    <div className="rounded-xl border border-blue-200 bg-blue-50 p-4 text-blue-900 shadow-sm">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-sm font-semibold">비동기 처리 상태</h2>
          <p className="mt-1 text-sm text-blue-800">
            pending → progress → result 단계로 진행률과 결과 이동을 안내합니다.
          </p>
        </div>
        <div className="flex items-center gap-2 text-xs font-medium">
          {["pending", "progress", "result"].map((step, index) => (
            <span
              key={step}
              className="rounded-full bg-white px-3 py-1 shadow-sm"
            >
              {index + 1}. {step}
            </span>
          ))}
        </div>
      </div>
      <div className="mt-4 h-2 overflow-hidden rounded-full bg-white">
        <div className="h-full w-2/3 rounded-full bg-academy-blue transition-all duration-500" />
      </div>
    </div>
  );
}

export function ResourcePage({ routePath }: { routePath?: string }) {
  const location = useLocation();
  const navigate = useNavigate();
  const currentPath = routePath ?? location.pathname;
  const route = useMemo(
    () => appRoutes.find((candidate) => candidate.path === currentPath),
    [currentPath],
  );
  const [state, setState] = useState<
    "loading" | "empty" | "error" | "permission" | "success"
  >("loading");
  const [page, setPage] = useState<PageResponse | null>(null);
  const [keyword, setKeyword] = useState("");
  const [reason, setReason] = useState("");
  const [dialogOpen, setDialogOpen] = useState(false);

  async function load() {
    if (!route) {
      setState("permission");
      return;
    }
    setState("loading");
    const result = await apiGet(
      `${apiPath(route.path)}${keyword ? `?keyword=${encodeURIComponent(keyword)}` : ""}`,
    );
    if (!result.success) {
      if (result.error?.code === "401") {
        localStorage.removeItem("academy.authenticated");
        navigate("/login", { replace: true });
        return;
      }
      setState(result.error?.code === "403" ? "permission" : "error");
      return;
    }
    setPage(result.data ?? null);
    setState((result.data?.items.length ?? 0) > 0 ? "success" : "empty");
  }

  useEffect(() => {
    void load();
  }, [currentPath]);

  async function save() {
    if (!route) return;
    const command = commandPathByRoute[route.path];
    if (!command) {
      setDialogOpen(true);
      return;
    }
    const result = await apiCommand(
      command.path,
      command.method,
      command.values,
      reason || "화면 처리",
    );
    setState(result.success ? "success" : "error");
    if (!result.success && result.error?.code === "401") {
      navigate("/login", { replace: true });
      return;
    }
    if (result.success) void load();
  }

  if (!route) return <PermissionState />;
  const columns = page?.items[0]
    ? Object.keys(page.items[0]).slice(0, 6)
    : ["항목", "상태", "처리일시"];
  const rows = page?.items ?? [];

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <p className="text-sm text-slate-500">
            Breadcrumb &gt; {route.group} &gt; {route.title}
          </p>
          <h1 className="mt-1 text-2xl font-bold tracking-tight">
            {route.title}
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            {route.operationId} · {route.role} · {routeCaption(route.path)}
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <button
            className="inline-flex h-9 items-center justify-center rounded-md border bg-white px-3 text-sm font-medium text-slate-700 shadow-sm transition-all duration-200 hover:bg-slate-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            onClick={() => setDialogOpen(true)}
          >
            사유 작업
          </button>
          <button
            className="inline-flex h-9 items-center justify-center rounded-md bg-academy-navy px-4 text-sm font-medium text-white shadow-sm transition-all duration-200 hover:bg-academy-navy/90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            onClick={save}
          >
            저장 또는 실행
          </button>
        </div>
      </div>

      <section className="rounded-xl border bg-white p-5 shadow-sm">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="text-sm font-semibold">검색조건</h2>
            <p className="mt-1 text-sm text-slate-500">
              키워드, 상태, 기간 조건을 선택한 경우에만 API 검색 조건으로
              사용합니다.
            </p>
          </div>
          <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-600">
            SearchFilterPanel
          </span>
        </div>
        <div className="grid gap-3 md:grid-cols-6">
          <input
            className="h-9 rounded-md border border-slate-300 bg-transparent px-3 text-sm shadow-sm transition-colors duration-200 placeholder:text-slate-400 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30 md:col-span-2"
            placeholder="검색어 입력"
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
          />
          <select className="h-9 rounded-md border border-slate-300 bg-transparent px-3 text-sm shadow-sm transition-colors duration-200 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30">
            <option>상태 전체</option>
            <option>활성</option>
            <option>중지</option>
          </select>
          <select className="h-9 rounded-md border border-slate-300 bg-transparent px-3 text-sm shadow-sm transition-colors duration-200 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30">
            <option>권한 전체</option>
            <option>R09</option>
            <option>authorized</option>
          </select>
          <input
            className="h-9 rounded-md border border-slate-300 bg-transparent px-3 text-sm shadow-sm transition-colors duration-200 focus-visible:border-academy-blue focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            type="date"
          />
          <button
            className="inline-flex h-9 items-center justify-center rounded-md border border-academy-blue bg-white px-4 text-sm font-medium text-academy-blue shadow-sm transition-all duration-200 hover:bg-blue-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-academy-blue/30"
            onClick={load}
          >
            조회
          </button>
        </div>
      </section>

      {state === "loading" ? <LoadingState /> : null}
      {state === "error" ? (
        <ErrorState message="서버 검증 실패, Excel 오류 행, batch 실패 또는 통신 오류가 발생했습니다." />
      ) : null}
      {state === "permission" ? <PermissionState /> : null}
      {state === "empty" ? <EmptyState /> : null}
      {state === "success" ? (
        <SuccessToast message="처리가 완료되었고 최신 목록을 조회했습니다." />
      ) : null}
      <AsyncImpactPanel path={route.path} />

      <section className="overflow-hidden rounded-xl border bg-white shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b px-5 py-4">
          <div>
            <h2 className="text-sm font-semibold">목록 테이블</h2>
            <p className="mt-1 text-xs text-slate-500">
              총 {page?.total ?? 0}건 · page {page?.page ?? 0} · size{" "}
              {page?.size ?? 20}
            </p>
          </div>
          <div className="flex gap-2">
            <button className="h-8 rounded-md border bg-white px-3 text-sm text-slate-700 transition-all duration-200 hover:bg-slate-50">
              컬럼
            </button>
            <button className="h-8 rounded-md border border-academy-blue bg-white px-3 text-sm font-medium text-academy-blue transition-all duration-200 hover:bg-blue-50">
              Excel
            </button>
          </div>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full min-w-[720px] text-left text-sm">
            <thead className="bg-slate-50 text-slate-500">
              <tr>
                {columns.map((column) => (
                  <th
                    className="h-10 px-3 align-middle font-medium"
                    key={column}
                  >
                    {column}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.length > 0 ? (
                rows.map((item, index) => (
                  <tr
                    className="border-t transition-colors duration-200 hover:bg-slate-50"
                    key={index}
                  >
                    {columns.map((column) => (
                      <td
                        className="p-3 align-middle text-slate-700"
                        key={column}
                      >
                        {String(item[column] ?? "-")}
                      </td>
                    ))}
                  </tr>
                ))
              ) : (
                <tr className="border-t">
                  <td
                    className="h-24 text-center text-slate-500"
                    colSpan={columns.length}
                  >
                    표시할 데이터가 없습니다.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3 border-t px-5 py-3 text-sm text-slate-500">
          <span>선택 0건</span>
          <div className="flex items-center gap-2">
            <button className="h-8 rounded-md border px-3 transition-all duration-200 hover:bg-slate-50">
              이전
            </button>
            <span className="rounded-md bg-slate-100 px-3 py-1">1</span>
            <button className="h-8 rounded-md border px-3 transition-all duration-200 hover:bg-slate-50">
              다음
            </button>
          </div>
        </div>
      </section>

      <section className="rounded-xl border bg-white p-5 shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="text-sm font-semibold">상세/탭 패널</h2>
            <p className="mt-1 text-sm text-slate-500">
              목록 선택 후 기본정보, 권한/이력, 감사/결과를 확인합니다.
            </p>
          </div>
          <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-600">
            DetailTabs · AuditTrailPanel
          </span>
        </div>
        <div className="mt-4 flex flex-wrap gap-2 text-sm">
          {["기본정보", "권한/이력", "감사/결과"].map((tab, index) => (
            <button
              key={tab}
              className={`rounded-md px-3 py-1.5 font-medium transition-all duration-200 ${index === 0 ? "bg-academy-navy text-white shadow-sm" : "bg-slate-100 text-slate-600 hover:bg-slate-200"}`}
            >
              {tab}
            </button>
          ))}
        </div>
        <div className="mt-4 rounded-lg border bg-slate-50 p-4 text-sm text-slate-600">
          변경 전후 값, 처리자, 처리일시는 감사 탭에서 API 조회 결과를 기준으로
          표시됩니다.
        </div>
      </section>

      <ConfirmReasonDialog
        open={dialogOpen}
        title="사유 확인"
        reason={reason}
        onReasonChange={setReason}
        onClose={() => setDialogOpen(false)}
        onConfirm={() => {
          setDialogOpen(false);
          void save();
        }}
      />
    </div>
  );
}
