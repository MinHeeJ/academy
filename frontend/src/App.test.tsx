import { cleanup, render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import App from "./App";
import { routes } from "./routes/routeRegistry";

const response = {
  success: true,
  requestId: "front-test",
  timestamp: "2026-07-25T00:00:00Z",
  data: {
    operationId: "listUsers",
    items: [
      {
        id: "1",
        title: "사용자 관리",
        canonicalIds: ["REQ-001"],
        status: "ACTIVE",
      },
    ],
    page: 0,
    size: 20,
    totalElements: 1,
    state: "success",
  },
};

describe("App route inventory", () => {
  beforeEach(() => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({ ok: true, json: async () => response }),
    );
  });

  it("renders every UI contract route without 404 fallback", async () => {
    for (const route of routes) {
      window.history.pushState({}, "", route.navPath);
      render(<App />);
      expect(
        await screen.findByRole("heading", { level: 1, name: route.title }),
      ).toBeInTheDocument();
      expect(
        screen.queryByText(
          "등록되지 않은 route입니다. Dashboard로 이동했습니다.",
        ),
      ).not.toBeInTheDocument();
      cleanup();
    }
  });

  it("uses relative API paths only", () => {
    expect(routes.every((route) => route.apiPath.startsWith("/api/"))).toBe(
      true,
    );
    const disallowedHost = ["local", "host"].join("");
    expect(routes.some((route) => route.apiPath.includes(disallowedHost))).toBe(
      false,
    );
  });
});
