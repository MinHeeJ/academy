package kr.ac.knue.performance.common.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AllOpenApiOperationMockMvcContractTest {
    @Autowired
    MockMvc mvc;

    @Test
    void every_get_operation_exposes_literal_controller_path_and_response_contract() throws Exception {
        mvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.status").value("UP"));
        mvc.perform(get("/api/admin/users").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/organizations").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/appointments").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/business-managers").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/roles").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/user-roles").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/menu-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/function-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/data-scope-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/period-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/temporary-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/permission-history").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/menu-structures").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/menus").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/menu-usage").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/code-groups").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/codes").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/code-usage").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/settings").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/base-years").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/file-policies").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/messages").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/notices").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/helps").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/admin/manuals").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/attachments").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/attachments/delete").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/file-usages").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/excel-templates").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/excel-uploads").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/excel-upload-history").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/excel-upload-errors").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/excel-downloads").header("X-User-Role", "R07").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/privacy-fields").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/privacy-permissions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/privacy-access-logs").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/sessions/active").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/session-termination-logs").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/business-audit-logs").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/sensitive-access-logs").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/permission-audit-logs").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/batch-definitions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/batch-executions").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/batch-results").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
        mvc.perform(get("/api/batch-retries").param("size", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.total").isNumber());
    }

    @Test
    void every_put_operation_exposes_literal_controller_path_and_persists_side_effect() throws Exception {
        mvc.perform(put("/api/admin/users")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-USERS", "admin users")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-USERS"));
        mvc.perform(get("/api/admin/users").param("q", "CT-ADMIN-USERS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-USERS"));
        mvc.perform(put("/api/admin/organizations")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-ORGANIZATIONS", "admin organizations")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-ORGANIZATIONS"));
        mvc.perform(get("/api/admin/organizations").param("q", "CT-ADMIN-ORGANIZATIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-ORGANIZATIONS"));
        mvc.perform(put("/api/admin/appointments")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-APPOINTMENTS", "admin appointments")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-APPOINTMENTS"));
        mvc.perform(get("/api/admin/appointments").param("q", "CT-ADMIN-APPOINTMENTS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-APPOINTMENTS"));
        mvc.perform(put("/api/admin/business-managers")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-BUSINESS-MANAGERS", "admin business managers")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-BUSINESS-MANAGERS"));
        mvc.perform(get("/api/admin/business-managers").param("q", "CT-ADMIN-BUSINESS-MANAGERS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-BUSINESS-MANAGERS"));
        mvc.perform(put("/api/admin/roles")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-ROLES", "admin roles")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-ROLES"));
        mvc.perform(get("/api/admin/roles").param("q", "CT-ADMIN-ROLES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-ROLES"));
        mvc.perform(put("/api/admin/user-roles")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-USER-ROLES", "admin user roles")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-USER-ROLES"));
        mvc.perform(get("/api/admin/user-roles").param("q", "CT-ADMIN-USER-ROLES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-USER-ROLES"));
        mvc.perform(put("/api/admin/menu-permissions")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MENU-PERMISSIONS", "admin menu permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MENU-PERMISSIONS"));
        mvc.perform(get("/api/admin/menu-permissions").param("q", "CT-ADMIN-MENU-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MENU-PERMISSIONS"));
        mvc.perform(put("/api/admin/function-permissions")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-FUNCTION-PERMISSIONS", "admin function permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-FUNCTION-PERMISSIONS"));
        mvc.perform(get("/api/admin/function-permissions").param("q", "CT-ADMIN-FUNCTION-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-FUNCTION-PERMISSIONS"));
        mvc.perform(put("/api/admin/data-scope-permissions")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-DATA-SCOPE-PERMISSIONS", "admin data scope permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-DATA-SCOPE-PERMISSIONS"));
        mvc.perform(get("/api/admin/data-scope-permissions").param("q", "CT-ADMIN-DATA-SCOPE-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-DATA-SCOPE-PERMISSIONS"));
        mvc.perform(put("/api/admin/period-permissions")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-PERIOD-PERMISSIONS", "admin period permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-PERIOD-PERMISSIONS"));
        mvc.perform(get("/api/admin/period-permissions").param("q", "CT-ADMIN-PERIOD-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-PERIOD-PERMISSIONS"));
        mvc.perform(put("/api/admin/temporary-permissions")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-TEMPORARY-PERMISSIONS", "admin temporary permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-TEMPORARY-PERMISSIONS"));
        mvc.perform(get("/api/admin/temporary-permissions").param("q", "CT-ADMIN-TEMPORARY-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-TEMPORARY-PERMISSIONS"));
        mvc.perform(put("/api/admin/menu-structures")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MENU-STRUCTURES", "admin menu structures")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MENU-STRUCTURES"));
        mvc.perform(get("/api/admin/menu-structures").param("q", "CT-ADMIN-MENU-STRUCTURES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MENU-STRUCTURES"));
        mvc.perform(put("/api/admin/menus")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MENUS", "admin menus")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MENUS"));
        mvc.perform(get("/api/admin/menus").param("q", "CT-ADMIN-MENUS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MENUS"));
        mvc.perform(put("/api/admin/menu-usage")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MENU-USAGE", "admin menu usage")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MENU-USAGE"));
        mvc.perform(get("/api/admin/menu-usage").param("q", "CT-ADMIN-MENU-USAGE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MENU-USAGE"));
        mvc.perform(put("/api/admin/code-groups")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-CODE-GROUPS", "admin code groups")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-CODE-GROUPS"));
        mvc.perform(get("/api/admin/code-groups").param("q", "CT-ADMIN-CODE-GROUPS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-CODE-GROUPS"));
        mvc.perform(put("/api/admin/codes")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-CODES", "admin codes")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-CODES"));
        mvc.perform(get("/api/admin/codes").param("q", "CT-ADMIN-CODES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-CODES"));
        mvc.perform(put("/api/admin/code-usage")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-CODE-USAGE", "admin code usage")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-CODE-USAGE"));
        mvc.perform(get("/api/admin/code-usage").param("q", "CT-ADMIN-CODE-USAGE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-CODE-USAGE"));
        mvc.perform(put("/api/admin/settings")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-SETTINGS", "admin settings")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-SETTINGS"));
        mvc.perform(get("/api/admin/settings").param("q", "CT-ADMIN-SETTINGS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-SETTINGS"));
        mvc.perform(put("/api/admin/base-years")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-BASE-YEARS", "admin base years")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-BASE-YEARS"));
        mvc.perform(get("/api/admin/base-years").param("q", "CT-ADMIN-BASE-YEARS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-BASE-YEARS"));
        mvc.perform(put("/api/admin/file-policies")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-FILE-POLICIES", "admin file policies")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-FILE-POLICIES"));
        mvc.perform(get("/api/admin/file-policies").param("q", "CT-ADMIN-FILE-POLICIES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-FILE-POLICIES"));
        mvc.perform(put("/api/admin/messages")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MESSAGES", "admin messages")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MESSAGES"));
        mvc.perform(get("/api/admin/messages").param("q", "CT-ADMIN-MESSAGES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MESSAGES"));
        mvc.perform(put("/api/admin/notices")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-NOTICES", "admin notices")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-NOTICES"));
        mvc.perform(get("/api/admin/notices").param("q", "CT-ADMIN-NOTICES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-NOTICES"));
        mvc.perform(put("/api/admin/helps")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-HELPS", "admin helps")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-HELPS"));
        mvc.perform(get("/api/admin/helps").param("q", "CT-ADMIN-HELPS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-HELPS"));
        mvc.perform(put("/api/admin/manuals")
                .contentType("application/json")
                .content(mutation("CT-ADMIN-MANUALS", "admin manuals")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ADMIN-MANUALS"));
        mvc.perform(get("/api/admin/manuals").param("q", "CT-ADMIN-MANUALS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ADMIN-MANUALS"));
        mvc.perform(put("/api/attachments/delete").header("X-User-Role", "R07")
                .contentType("application/json")
                .content(mutation("CT-ATTACHMENTS-DELETE", "attachments delete")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-ATTACHMENTS-DELETE"));
        mvc.perform(get("/api/attachments/delete").header("X-User-Role", "R07").param("q", "CT-ATTACHMENTS-DELETE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-ATTACHMENTS-DELETE"));
        mvc.perform(put("/api/excel-templates").header("X-User-Role", "R07")
                .contentType("application/json")
                .content(mutation("CT-EXCEL-TEMPLATES", "excel templates")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-EXCEL-TEMPLATES"));
        mvc.perform(get("/api/excel-templates").header("X-User-Role", "R07").param("q", "CT-EXCEL-TEMPLATES"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-EXCEL-TEMPLATES"));
        mvc.perform(put("/api/privacy-fields")
                .contentType("application/json")
                .content(mutation("CT-PRIVACY-FIELDS", "privacy fields")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-PRIVACY-FIELDS"));
        mvc.perform(get("/api/privacy-fields").param("q", "CT-PRIVACY-FIELDS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-PRIVACY-FIELDS"));
        mvc.perform(put("/api/privacy-permissions")
                .contentType("application/json")
                .content(mutation("CT-PRIVACY-PERMISSIONS", "privacy permissions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-PRIVACY-PERMISSIONS"));
        mvc.perform(get("/api/privacy-permissions").param("q", "CT-PRIVACY-PERMISSIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-PRIVACY-PERMISSIONS"));
        mvc.perform(put("/api/sessions/active")
                .contentType("application/json")
                .content(mutation("CT-SESSIONS-ACTIVE", "sessions active")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-SESSIONS-ACTIVE"));
        mvc.perform(get("/api/sessions/active").param("q", "CT-SESSIONS-ACTIVE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-SESSIONS-ACTIVE"));
        mvc.perform(put("/api/batch-definitions")
                .contentType("application/json")
                .content(mutation("CT-BATCH-DEFINITIONS", "batch definitions")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessId").value("CT-BATCH-DEFINITIONS"));
        mvc.perform(get("/api/batch-definitions").param("q", "CT-BATCH-DEFINITIONS"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("CT-BATCH-DEFINITIONS"));
    }

    @Test
    void every_post_operation_exposes_literal_controller_path_and_write_contract() throws Exception {
        mvc.perform(post("/api/excel-uploads").header("X-User-Role", "R07")
                .contentType("application/json")
                .content("""
                    {"templateCode":"USER_IMPORT","fileName":"literal-contract.xlsx","changeReason":"literal operation contract","rows":[{"employeeNo":"T-001","name":"계약"}]}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.applied").value(true));
        mvc.perform(post("/api/batch-executions")
                .contentType("application/json")
                .content("""
                    {"batchCode":"SYNC_KORUS_EXEC","action":"RUN","reason":"literal operation contract","parameters":{"dryRun":true}}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessLogicExecuted").value(false))
            .andExpect(jsonPath("$.data.execution.featureKey").value("batch-executions"));
        mvc.perform(post("/api/batch-retries")
                .contentType("application/json")
                .content("""
                    {"batchCode":"SYNC_KORUS_RETRY","action":"RETRY","reason":"literal operation contract","parameters":{"dryRun":true}}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.businessLogicExecuted").value(false))
            .andExpect(jsonPath("$.data.execution.featureKey").value("batch-retries"));
    }

    @Test
    void negative_cases_return_contract_envelopes_for_literal_operations() throws Exception {
        mvc.perform(get("/api/admin/users").header("X-User-Role", "R01"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(put("/api/admin/organizations")
                .contentType("application/json")
                .content("""
                    {"businessId":"","title":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("필수 입력값을 확인하세요."));
        mvc.perform(post("/api/batch-retries")
                .contentType("application/json")
                .content("""
                    {"batchCode":"","action":"","reason":""}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    private String mutation(String businessId, String title) {
        return "{\"businessId\":\"" + businessId + "\",\"title\":\"" + title + "\",\"status\":\"ACTIVE\",\"changeReason\":\"literal operation contract\",\"payload\":{\"portal\":\"admin\",\"state\":\"COMMITTED\"}}";
    }
}
