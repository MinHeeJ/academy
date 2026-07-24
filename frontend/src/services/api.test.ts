import { afterEach, describe, expect, it, vi } from "vitest";
import { getPaged, login, saveRecord } from "./api";

describe("API client", () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("uses relative /api paths without hardcoded localhost endpoints", async () => {
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue({
      ok: true,
      json: async () => ({
        success: true,
        data: { loginId: "admin", fullName: "시스템관리자", roles: "R09" },
        error: null,
        requestId: "req-login",
      }),
    } as Response);

    await expect(login("admin", "secret")).resolves.toMatchObject({
      loginId: "admin",
    });

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/auth/login",
      expect.objectContaining({ method: "POST" }),
    );
    expect(fetchMock.mock.calls[0][0]).not.toContain("http://localhost:8080");
  });

  it("sends list queries and mutations to caller-supplied relative API paths", async () => {
    const fetchMock = vi
      .spyOn(globalThis, "fetch")
      .mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          success: true,
          data: {
            items: [],
            page: { page: 0, size: 20, totalElements: 0, totalPages: 0 },
          },
          error: null,
          requestId: "req-list",
        }),
      } as Response)
      .mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          success: true,
          data: {
            id: "REC-1",
            status: "ACTIVE",
            changedAt: "2026-07-24T00:00:00Z",
          },
          error: null,
          requestId: "req-save",
        }),
      } as Response);

    await expect(
      getPaged("/api/admin/users", "김", "ACTIVE"),
    ).resolves.toMatchObject({ items: [] });
    await expect(
      saveRecord("/api/admin/users", { title: "김교원" }),
    ).resolves.toMatchObject({ id: "REC-1" });

    expect(fetchMock.mock.calls[0][0]).toBe(
      "/api/admin/users?page=0&size=20&keyword=%EA%B9%80&filter=ACTIVE",
    );
    expect(fetchMock.mock.calls[1][0]).toBe("/api/admin/users");
    for (const [url] of fetchMock.mock.calls) {
      expect(String(url)).toMatch(/^\/api\//);
      expect(String(url)).not.toContain("http://localhost:8080");
    }
  });
});
