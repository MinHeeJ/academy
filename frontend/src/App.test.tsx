import { render, screen, waitFor } from "@testing-library/react";
import { beforeEach, expect, it, vi } from "vitest";
import App from "./App";
beforeEach(() => {
  window.history.pushState(null, "", "/admin/users");
  globalThis.fetch = vi.fn().mockResolvedValue({
    ok: true,
    json: async () => ({
      success: true,
      code: "OK",
      message: "정상",
      data: {
        items: [
          {
            recordId: 1,
            featureKey: "admin-users",
            businessId: "USR-001",
            title: "시드 관리자",
            status: "ACTIVE",
            ownerName: "seed-admin",
            sourceId: "CMN-FR-001",
            payload: {},
            updatedAt: new Date().toISOString(),
          },
        ],
        page: 0,
        size: 20,
        total: 1,
        feature: "사용자 관리",
        allowedRoles: ["R09"],
      },
      requestId: "test",
      timestamp: new Date().toISOString(),
    }),
  }) as unknown as typeof fetch;
});
it("renders required admin route with success table state", async () => {
  render(<App />);
  expect(
    screen.getByRole("heading", { name: "사용자 관리" }),
  ).toBeInTheDocument();
  await waitFor(() =>
    expect(screen.getByText("success: 조회 성공")).toBeInTheDocument(),
  );
  expect(screen.getAllByText("시드 관리자").length).toBeGreaterThan(0);
});
it("renders no 404 shell for batch operations route", () => {
  window.history.pushState(null, "", "/operations/batches");
  render(<App />);
  expect(
    screen.getByRole("heading", { name: "배치 운영" }),
  ).toBeInTheDocument();
});
