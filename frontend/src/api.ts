import type { RouteContract } from "./contracts";

export type ApiResponse<T> = {
  canonical_id: string;
  source_id: string | null;
  success: boolean;
  data: T;
  error: { code: string; message: string } | null;
  requestId: string;
};
export type GenericList = {
  items: Array<Record<string, unknown>>;
  page: number;
  total: number;
};

const headers = { "Content-Type": "application/json", "X-Role": "R09" };

export async function fetchList(
  contract: RouteContract,
  filter: string,
): Promise<ApiResponse<GenericList>> {
  const url = new URL(
    contract.operationId === "updateCodeUsage"
      ? "/api/admin/code-usage"
      : contract.apiPath,
    window.location.origin,
  );
  if (filter) url.searchParams.set("filter", filter);
  const response = await fetch(url.pathname + url.search, { headers });
  const body = await response.json();
  if (!response.ok) throw body;
  return body;
}

export async function patchCodeUsage(
  codeId: string,
): Promise<ApiResponse<Record<string, unknown>>> {
  const response = await fetch(
    `/api/admin/code-usage/${encodeURIComponent(codeId)}`,
    {
      method: "PATCH",
      headers,
      body: JSON.stringify({
        useYn: false,
        validTo: "2026-12-31",
        reason: "화면 사용중지 요청",
      }),
    },
  );
  const body = await response.json();
  if (!response.ok) throw body;
  return body;
}

export async function createExcelUpload(): Promise<
  ApiResponse<Record<string, unknown>>
> {
  const response = await fetch("/api/admin/excel/uploads", {
    method: "POST",
    headers: { ...headers, "X-Role": "R07" },
    body: JSON.stringify({
      businessType: "COMMON_CODE",
      totalRows: 10,
      errorRows: 1,
    }),
  });
  const body = await response.json();
  if (!response.ok) throw body;
  return body;
}

export async function createFile(): Promise<
  ApiResponse<Record<string, unknown>>
> {
  const response = await fetch("/api/files", {
    method: "POST",
    headers,
    body: JSON.stringify({ originalName: "평가자료_증빙.pdf", size: 1200000 }),
  });
  const body = await response.json();
  if (!response.ok) throw body;
  return body;
}
