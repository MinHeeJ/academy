export type ApiResponse<T> = {
  success: boolean;
  data: T | null;
  error: {
    code: string;
    message: string;
    requestId: string;
    fieldErrors?: Array<{ field: string; reason: string }>;
  } | null;
  requestId: string;
};

export type ApiErrorDetails = {
  code?: string;
  message: string;
  requestId?: string;
  fieldErrors?: Array<{ field: string; reason: string }>;
};

export type PagedResult = {
  items: Array<Record<string, unknown>>;
  page: {
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
  };
};

function toApiError<T>(envelope: ApiResponse<T>, fallback: string) {
  const details: ApiErrorDetails = {
    code: envelope.error?.code,
    message: envelope.error?.message ?? fallback,
    requestId: envelope.error?.requestId ?? envelope.requestId,
    fieldErrors: envelope.error?.fieldErrors,
  };
  const error = new Error(details.message) as Error & {
    details: ApiErrorDetails;
  };
  error.details = details;
  return error;
}

export async function getPaged(
  path: string,
  keyword: string,
  filter: string,
): Promise<PagedResult> {
  const params = new URLSearchParams({ page: "0", size: "20" });
  if (keyword.trim()) params.set("keyword", keyword.trim());
  if (filter) params.set("filter", filter);
  const response = await fetch(`${path}?${params.toString()}`, {
    headers: { "X-Role": "R09" },
  });
  const envelope = (await response.json()) as ApiResponse<PagedResult>;
  if (!response.ok || !envelope.success || !envelope.data) {
    throw toApiError(envelope, "조회 중 오류가 발생했습니다.");
  }
  return envelope.data;
}

export async function saveRecord(
  path: string,
  body: Record<string, unknown>,
  method = "POST",
) {
  const response = await fetch(path, {
    method,
    headers: { "Content-Type": "application/json", "X-Role": "R09" },
    body: JSON.stringify(body),
  });
  const envelope = (await response.json()) as ApiResponse<{
    id: string;
    status: string;
    changedAt: string;
  }>;
  if (!response.ok || !envelope.success) {
    throw toApiError(envelope, "저장 중 오류가 발생했습니다.");
  }
  return envelope.data;
}

export async function login(loginId: string, password: string) {
  const response = await fetch("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ loginId, password }),
  });
  const envelope = (await response.json()) as ApiResponse<{
    loginId: string;
    fullName: string;
    roles: string;
  }>;
  if (!response.ok || !envelope.success || !envelope.data) {
    throw toApiError(envelope, "로그인 중 오류가 발생했습니다.");
  }
  return envelope.data;
}
