import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { App } from "./App";
import { appRoutes } from "./routes";

const fetchMock = vi.fn();

beforeEach(() => {
  localStorage.clear();
  fetchMock.mockReset();
  fetchMock.mockImplementation(async () => ({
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
  }));
  vi.stubGlobal("fetch", fetchMock as unknown as typeof fetch);
});

describe("screen inventory routes", () => {
  it("redirects unauthenticated protected routes to login before calling admin APIs", async () => {
    render(
      <MemoryRouter initialEntries={["/admin/organizations"]}>
        <App />
      </MemoryRouter>,
    );

    expect(
      await screen.findByRole("heading", { name: "공통기능 로그인" }),
    ).toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("redirects to login and clears stale auth state when an admin API returns 401", async () => {
    localStorage.setItem("academy.authenticated", "true");
    fetchMock.mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: async () => ({
        success: false,
        error: { code: "UNAUTHORIZED", message: "인증이 필요합니다" },
      }),
    });

    render(
      <MemoryRouter initialEntries={["/admin/roles"]}>
        <App />
      </MemoryRouter>,
    );

    expect(
      await screen.findByRole("heading", { name: "공통기능 로그인" }),
    ).toBeInTheDocument();
    expect(localStorage.getItem("academy.authenticated")).toBeNull();
  });

  it("renders every protected route without 404", async () => {
    localStorage.setItem("academy.authenticated", "true");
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
    localStorage.setItem("academy.authenticated", "true");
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
