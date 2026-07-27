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

export async function apiGet(path: string): Promise<ApiResponse<PageResponse>> {
  const response = await fetch(path, {
    credentials: "include",
    headers: { "X-Role-Code": "R09" },
  });
  if (!response.ok) {
    if (response.status === 401) {
      localStorage.removeItem("academy.authenticated");
    }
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
    headers: { "Content-Type": "application/json", "X-Role-Code": "R09" },
    body: JSON.stringify({ values, reason }),
  });
  if (!response.ok) {
    if (response.status === 401) {
      localStorage.removeItem("academy.authenticated");
    }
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
    if (response.status === 401) {
      localStorage.removeItem("academy.authenticated");
    }
    return {
      success: false,
      error: {
        code: String(response.status),
        message: "로그인에 실패했습니다",
      },
    };
  }
  return response.json();
}
