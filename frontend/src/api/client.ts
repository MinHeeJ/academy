export type ApiEnvelope<T> = {
  success: boolean;
  requestId: string;
  data?: T;
  error?: { code: string; message: string };
  timestamp: string;
};

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
): Promise<ApiEnvelope<T>> {
  const response = await fetch(path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      "X-User-Role": "R09",
      ...(options.headers ?? {}),
    },
  });
  const envelope = (await response.json()) as ApiEnvelope<T>;
  if (!response.ok || !envelope.success) {
    throw envelope;
  }
  return envelope;
}
