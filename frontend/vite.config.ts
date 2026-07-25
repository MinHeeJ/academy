import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";
import type { PreviewOptions } from "vite";

export default defineConfig({
  plugins: [react()],
  preview: {
    allowedHosts: true,
  } as PreviewOptions & { allowedHosts: true },
  test: {
    environment: "jsdom",
    globals: true,
    setupFiles: "./src/test/setup.ts",
    testTimeout: 15000,
  },
});
