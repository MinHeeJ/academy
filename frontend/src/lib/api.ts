export type ApiResponse<T> = {
  success: boolean;
  code: string;
  message: string;
  data: T;
  requestId: string;
  timestamp: string;
};
export type FeatureRecord = {
  recordId: number;
  featureKey: string;
  businessId: string;
  title: string;
  status: string;
  ownerName: string;
  sourceId: string;
  payload: Record<string, unknown>;
  updatedAt: string;
};
export type ListPayload = {
  items: FeatureRecord[];
  page: number;
  size: number;
  total: number;
  feature: string;
  allowedRoles: string[];
};
async function request<T>(
  path: string,
  init?: RequestInit,
): Promise<ApiResponse<T>> {
  const response = await fetch(path, {
    ...init,
    headers: { "Content-Type": "application/json", ...(init?.headers ?? {}) },
  });
  const body = (await response.json()) as ApiResponse<T>;
  if (!response.ok || !body.success)
    throw new Error(body.message || "요청 처리 중 오류가 발생했습니다.");
  return body;
}
export function fetchList(path: string, query: string) {
  const qs = query.trim() ? `?q=${encodeURIComponent(query.trim())}` : "";
  return request<ListPayload>(`${path}${qs}`);
}
export function saveRecord(path: string, title: string, changeReason: string) {
  return request<FeatureRecord>(path, {
    method: "PUT",
    body: JSON.stringify({
      businessId: `UI-${Date.now()}`,
      title,
      status: "ACTIVE",
      changeReason,
      payload: { source: "ui" },
    }),
  });
}
export function postExcelUpload(path: string) {
  return request(path, {
    method: "POST",
    body: JSON.stringify({
      templateCode: "COMMON_TEMPLATE",
      fileName: "common-upload.xlsx",
      changeReason: "UI 검증 실행",
      rows: [{ employeeNo: "A001", name: "정상행" }],
    }),
  });
}
export function postBatchExecution(path: string) {
  return request(path, {
    method: "POST",
    body: JSON.stringify({
      batchCode: "COMMON_SYNC",
      action: "RUN",
      reason: "UI 수동 실행",
      parameters: { dryRun: true },
    }),
  });
}
