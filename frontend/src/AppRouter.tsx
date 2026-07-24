import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell } from "./layout/AppShell";
import { RoutePage } from "./pages/RoutePages";
import { routeContracts } from "./contracts";

const getContract = (route: string) => {
  const contract = routeContracts.find((item) => item.route === route);
  if (!contract) throw new Error(`Missing route contract for ${route}`);
  return contract;
};

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<Navigate to="/admin/users" replace />} />
        <Route path="admin" element={<Navigate to="/admin/users" replace />} />
        <Route
          path="admin/users"
          element={<RoutePage contract={getContract("/admin/users")} />}
        />
        <Route
          path="admin/organizations"
          element={<RoutePage contract={getContract("/admin/organizations")} />}
        />
        <Route
          path="admin/positions"
          element={<RoutePage contract={getContract("/admin/positions")} />}
        />
        <Route
          path="admin/business-assignments"
          element={
            <RoutePage contract={getContract("/admin/business-assignments")} />
          }
        />
        <Route
          path="admin/roles"
          element={<RoutePage contract={getContract("/admin/roles")} />}
        />
        <Route
          path="admin/user-roles"
          element={<RoutePage contract={getContract("/admin/user-roles")} />}
        />
        <Route
          path="admin/menu-permissions"
          element={
            <RoutePage contract={getContract("/admin/menu-permissions")} />
          }
        />
        <Route
          path="admin/function-permissions"
          element={
            <RoutePage contract={getContract("/admin/function-permissions")} />
          }
        />
        <Route
          path="admin/data-scope-permissions"
          element={
            <RoutePage
              contract={getContract("/admin/data-scope-permissions")}
            />
          }
        />
        <Route
          path="admin/period-permissions"
          element={
            <RoutePage contract={getContract("/admin/period-permissions")} />
          }
        />
        <Route
          path="admin/temporary-permissions"
          element={
            <RoutePage contract={getContract("/admin/temporary-permissions")} />
          }
        />
        <Route
          path="admin/authorization-change-logs"
          element={
            <RoutePage
              contract={getContract("/admin/authorization-change-logs")}
            />
          }
        />
        <Route
          path="admin/menu-tree"
          element={<RoutePage contract={getContract("/admin/menu-tree")} />}
        />
        <Route
          path="admin/menus"
          element={<RoutePage contract={getContract("/admin/menus")} />}
        />
        <Route
          path="admin/menu-usage"
          element={<RoutePage contract={getContract("/admin/menu-usage")} />}
        />
        <Route
          path="admin/code-groups"
          element={<RoutePage contract={getContract("/admin/code-groups")} />}
        />
        <Route
          path="admin/codes"
          element={<RoutePage contract={getContract("/admin/codes")} />}
        />
        <Route
          path="admin/code-usage"
          element={<RoutePage contract={getContract("/admin/code-usage")} />}
        />
        <Route
          path="admin/system-settings"
          element={
            <RoutePage contract={getContract("/admin/system-settings")} />
          }
        />
        <Route
          path="admin/base-years"
          element={<RoutePage contract={getContract("/admin/base-years")} />}
        />
        <Route
          path="admin/file-policies"
          element={<RoutePage contract={getContract("/admin/file-policies")} />}
        />
        <Route
          path="admin/messages"
          element={<RoutePage contract={getContract("/admin/messages")} />}
        />
        <Route
          path="admin/notices"
          element={<RoutePage contract={getContract("/admin/notices")} />}
        />
        <Route
          path="admin/help-topics"
          element={<RoutePage contract={getContract("/admin/help-topics")} />}
        />
        <Route
          path="admin/manuals"
          element={<RoutePage contract={getContract("/admin/manuals")} />}
        />
        <Route
          path="admin/security/permissions"
          element={
            <RoutePage contract={getContract("/admin/security/permissions")} />
          }
        />
        <Route
          path="admin/audit/logs"
          element={<RoutePage contract={getContract("/admin/audit/logs")} />}
        />
        <Route
          path="admin/codes/usage"
          element={<RoutePage contract={getContract("/admin/codes/usage")} />}
        />
        <Route
          path="admin/ui/states"
          element={<RoutePage contract={getContract("/admin/ui/states")} />}
        />
        <Route
          path="admin/excel/uploads"
          element={<RoutePage contract={getContract("/admin/excel/uploads")} />}
        />
        <Route
          path="files"
          element={<RoutePage contract={getContract("/files")} />}
        />
        <Route
          path="admin/observability/request-traces"
          element={
            <RoutePage
              contract={getContract("/admin/observability/request-traces")}
            />
          }
        />
        <Route
          path="admin/quality-gates"
          element={<RoutePage contract={getContract("/admin/quality-gates")} />}
        />
        <Route
          path="admin/batch/jobs"
          element={<RoutePage contract={getContract("/admin/batch/jobs")} />}
        />
        <Route
          path="admin/korus/users"
          element={<RoutePage contract={getContract("/admin/korus/users")} />}
        />
        <Route
          path="health"
          element={<RoutePage contract={getContract("/health")} />}
        />
        <Route
          path="api/health"
          element={<RoutePage contract={getContract("/health")} />}
        />
        <Route
          path="admin/ui/reference"
          element={<RoutePage contract={getContract("/admin/ui/reference")} />}
        />
        <Route path="*" element={<Navigate to="/admin/users" replace />} />
      </Route>
    </Routes>
  );
}
