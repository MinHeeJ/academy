import "@testing-library/jest-dom/vitest";
import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import App from "./App";

describe("T-REQ-001-RED canonical_id=REQ-001 source_id=CMN-FR-001 frontend route contract", () => {
  it("renders admin shell trace for user management route", () => {
    window.history.pushState({}, "", "/admin/users");
    render(<App />);
    expect(screen.getByText("사용자 관리")).toBeInTheDocument();
    expect(screen.getByText(/REQ-001/)).toBeInTheDocument();
    expect(screen.getByText(/CMN-FR-001/)).toBeInTheDocument();
  });
});
