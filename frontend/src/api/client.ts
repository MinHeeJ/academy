export type ApiResponse<T> = {
  success: boolean;
  data?: T;
  error?: { code: string; message: string };
  requestId?: string;
};
export type PageResponse = {
  items: Record<string, unknown>[];
  page: number;
  size: number;
  total: number;
};

const SESSION_STORAGE_KEY = "academy.sessionId";
const ROLE_STORAGE_KEY = "academy.roleCode";

function storedValue(key: string) {
  if (typeof window === "undefined") return "";
  return window.localStorage.getItem(key) ?? "";
}

function authHeaders(contentType?: string) {
  const headers: Record<string, string> = {
    "X-Role-Code": storedValue(ROLE_STORAGE_KEY) || "R09",
  };
  const sessionId = storedValue(SESSION_STORAGE_KEY);
  if (contentType) headers["Content-Type"] = contentType;
  if (sessionId) headers.Authorization = `Bearer ${sessionId}`;
  return headers;
}

function persistSession(data: Record<string, unknown> | undefined) {
  if (typeof window === "undefined" || !data) return;
  const sessionId = data.sessionId;
  const roleCode = data.roleCode;
  if (typeof sessionId === "string" && sessionId.trim()) {
    window.localStorage.setItem(SESSION_STORAGE_KEY, sessionId);
  }
  if (typeof roleCode === "string" && roleCode.trim()) {
    window.localStorage.setItem(ROLE_STORAGE_KEY, roleCode);
  }
}

export async function apiGet(path: string): Promise<ApiResponse<PageResponse>> {
  const response = await fetch(path, {
    credentials: "include",
    headers: authHeaders(),
  });
  if (!response.ok) {
    return {
      success: false,
      error: {
        code: String(response.status),
        message: "서버 요청에 실패했습니다",
      },
    };
  }
  return response.json();
}

export async function apiCommand(
  path: string,
  method: "POST" | "PUT" | "PATCH" | "DELETE",
  values: Record<string, unknown>,
  reason: string,
): Promise<ApiResponse<Record<string, unknown>>> {
  const response = await fetch(path, {
    method,
    credentials: "include",
    headers: authHeaders("application/json"),
    body: JSON.stringify({ values, reason }),
  });
  if (!response.ok) {
    return {
      success: false,
      error: {
        code: String(response.status),
        message: "처리 요청에 실패했습니다",
      },
    };
  }
  return response.json();
}

export async function login(
  userId: string,
  password: string,
): Promise<ApiResponse<Record<string, unknown>>> {
  const response = await fetch("/api/auth/login", {
    method: "POST",
    credentials: "include",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ userId, password }),
  });
  if (!response.ok) {
    return {
      success: false,
      error: {
        code: String(response.status),
        message: "로그인에 실패했습니다",
      },
    };
  }
  const result = await response.json();
  persistSession(result.data);
  return result;
}
