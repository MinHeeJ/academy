import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { Layout } from "./components/Layout";
import { defaultRoute } from "./screens";
import { AdminUsersPage } from "./pages/AdminUsersPage";
import { AdminOrganizationsPage } from "./pages/AdminOrganizationsPage";
import { AdminRolesPermissionsPage } from "./pages/AdminRolesPermissionsPage";
import { AdminMenusPage } from "./pages/AdminMenusPage";
import { AdminCodesSettingsPage } from "./pages/AdminCodesSettingsPage";
import { FilesAttachmentsPage } from "./pages/FilesAttachmentsPage";
import { FilesExcelPage } from "./pages/FilesExcelPage";
import { SecurityPrivacyPage } from "./pages/SecurityPrivacyPage";
import { SecurityAuditPage } from "./pages/SecurityAuditPage";
import { OperationsBatchesPage } from "./pages/OperationsBatchesPage";

export function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Navigate to={defaultRoute} replace />} />
          <Route path="/admin/users" element={<AdminUsersPage />} />
          <Route
            path="/admin/organizations"
            element={<AdminOrganizationsPage />}
          />
          <Route
            path="/admin/roles-permissions"
            element={<AdminRolesPermissionsPage />}
          />
          <Route path="/admin/menus" element={<AdminMenusPage />} />
          <Route
            path="/admin/codes-settings"
            element={<AdminCodesSettingsPage />}
          />
          <Route path="/files/attachments" element={<FilesAttachmentsPage />} />
          <Route path="/files/excel" element={<FilesExcelPage />} />
          <Route path="/security/privacy" element={<SecurityPrivacyPage />} />
          <Route path="/security/audit" element={<SecurityAuditPage />} />
          <Route
            path="/operations/batches"
            element={<OperationsBatchesPage />}
          />
          <Route path="*" element={<Navigate to={defaultRoute} replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
