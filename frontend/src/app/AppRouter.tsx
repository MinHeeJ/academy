import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell } from "./components/AppShell";
import { LoginPage } from "./pages/LoginPage";
import { NotFoundPage } from "./pages/NotFoundPage";
import { AdminScreenPage } from "./pages/AdminScreenPage";
import { screens } from "./screens";

export function AppRouter() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<AppShell />}>
        <Route index element={<Navigate to="/admin/users" replace />} />
        {screens.map((screen) => (
          <Route
            key={screen.route}
            path={screen.route}
            element={<AdminScreenPage route={screen.route} />}
          />
        ))}
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}
