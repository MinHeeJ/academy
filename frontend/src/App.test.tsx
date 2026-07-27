import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { apiGet, login } from "./api/client";
import { App } from "./App";
import { appRoutes } from "./routes";

beforeEach(() => {
  localStorage.clear();
  vi.stubGlobal(
    "fetch",
    vi.fn(async (path: string) => ({
      ok: true,
      json: async () => ({
        success: true,
        data: {
          items: [{ id: "ROW-1", status: "ACTIVE" }],
          page: 0,
          size: 20,
          total: 1,
        },
        requestId: "test",
      }),
    })) as unknown as typeof fetch,
  );
});

describe("api client auth handoff", () => {
  it("stores login session id and sends it as bearer fallback for admin calls", async () => {
    const fetchMock = vi.fn(async (path: string) => ({
      ok: true,
      json: async () =>
        path === "/api/auth/login"
          ? {
              success: true,
              data: { sessionId: "session-123", roleCode: "R09" },
              requestId: "login-test",
            }
          : {
              success: true,
              data: { items: [], page: 0, size: 20, total: 0 },
              requestId: "list-test",
            },
    })) as unknown as typeof fetch;
    vi.stubGlobal("fetch", fetchMock);

    await login("admin", "password");
    await apiGet("/api/admin/users");

    expect(fetchMock).toHaveBeenLastCalledWith(
      "/api/admin/users",
      expect.objectContaining({
        headers: expect.objectContaining({
          Authorization: "Bearer session-123",
          "X-Role-Code": "R09",
        }),
      }),
    );
  });
});

describe("screen inventory routes", () => {
  it("renders every protected route without 404", async () => {
    for (const route of appRoutes) {
      render(
        <MemoryRouter initialEntries={[route.path]}>
          <App />
        </MemoryRouter>,
      );
      expect((await screen.findAllByText(route.title)).length).toBeGreaterThan(
        0,
      );
    }
  });

  it("uses relative api paths only", async () => {
    render(
      <MemoryRouter initialEntries={["/admin/users"]}>
        <App />
      </MemoryRouter>,
    );
    await screen.findByText("사용자 관리");
    const calls = (fetch as unknown as ReturnType<typeof vi.fn>).mock.calls.map(
      (call) => String(call[0]),
    );
    expect(calls.every((url) => url.startsWith("/api/"))).toBe(true);
    expect(calls.every((url) => !/^https?:/.test(url))).toBe(true);
  });
});
