import { Navigate, Outlet, Route, Routes } from "react-router-dom";
import { AppShell } from "./components/AppShell";
import { LoginPage } from "./pages/LoginPage";
import {
  AppointmentsPage,
  BaseYearsPage,
  CodeDetailsPage,
  CodeGroupsPage,
  FilePoliciesPage,
  MenusPage,
  OrganizationsPage,
  PermissionsPage,
  RolesPage,
  SettingsPage,
  UserRolesPage,
  UsersPage,
} from "./pages/admin/AdminPages";
import {
  AttachmentsPage,
  ExcelDownloadsPage,
  ExcelTemplatesPage,
  ExcelUploadsPage,
} from "./pages/data/DataPages";
import {
  AuditLogsPage,
  PrivacyPoliciesPage,
  SessionsPage,
} from "./pages/security/SecurityPages";
import {
  BatchDefinitionsPage,
  BatchResultsPage,
  BatchRunsPage,
} from "./pages/operations/OperationPages";

function ProtectedRoutes() {
  const authenticated =
    localStorage.getItem("academy.authenticated") === "true";
  return authenticated ? <Outlet /> : <Navigate to="/login" replace />;
}

export function AppRouter() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoutes />}>
        <Route element={<AppShell />}>
          <Route path="/" element={<Navigate to="/admin/users" replace />} />
          <Route path="/admin/users" element={<UsersPage />} />
          <Route path="/admin/organizations" element={<OrganizationsPage />} />
          <Route path="/admin/appointments" element={<AppointmentsPage />} />
          <Route path="/admin/roles" element={<RolesPage />} />
          <Route path="/admin/user-roles" element={<UserRolesPage />} />
          <Route path="/admin/permissions" element={<PermissionsPage />} />
          <Route path="/admin/menus" element={<MenusPage />} />
          <Route path="/admin/code-groups" element={<CodeGroupsPage />} />
          <Route path="/admin/code-details" element={<CodeDetailsPage />} />
          <Route path="/admin/settings" element={<SettingsPage />} />
          <Route path="/admin/base-years" element={<BaseYearsPage />} />
          <Route path="/admin/file-policies" element={<FilePoliciesPage />} />
          <Route path="/files/attachments" element={<AttachmentsPage />} />
          <Route path="/excel/templates" element={<ExcelTemplatesPage />} />
          <Route path="/excel/uploads" element={<ExcelUploadsPage />} />
          <Route path="/excel/downloads" element={<ExcelDownloadsPage />} />
          <Route
            path="/security/privacy-policies"
            element={<PrivacyPoliciesPage />}
          />
          <Route path="/security/sessions" element={<SessionsPage />} />
          <Route path="/security/audit-logs" element={<AuditLogsPage />} />
          <Route
            path="/operations/batch-definitions"
            element={<BatchDefinitionsPage />}
          />
          <Route path="/operations/batch-runs" element={<BatchRunsPage />} />
          <Route
            path="/operations/batch-results"
            element={<BatchResultsPage />}
          />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/admin/users" replace />} />
    </Routes>
  );
}
