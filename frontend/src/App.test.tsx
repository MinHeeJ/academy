import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { App } from "./App";
import { appRoutes } from "./routes";

beforeEach(() => {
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
