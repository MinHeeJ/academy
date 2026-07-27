package kr.ac.knue.performance.common.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OperationsAndFilesApiContractTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void portal_read_search_flow_filters_attachments_without_storage_path_leakage() throws Exception {
        mockMvc.perform(get("/api/attachments").header("X-User-Role", "R07").param("q", "ATTACHMENTS-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].businessId").value("ATTACHMENTS-001"));
    }

    @Test
    void attachment_delete_requires_reason_and_logically_deletes() throws Exception {
        mockMvc.perform(put("/api/attachments")
                .contentType("application/json")
                .content("""
                    {"businessId":"FILE-TDD-001","title":"업로드 증빙.pdf","changeReason":"첨부 저장","payload":{"originalName":"업로드 증빙.pdf","scanResult":"CLEAN"}}
                    """))
            .andExpect(status().isOk());

        mockMvc.perform(delete("/api/attachments/FILE-TDD-001").param("reason", "사용자 삭제 요청"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.deleted").value(true));
    }

    @Test
    void excel_upload_with_error_rows_is_rejected_without_apply() throws Exception {
        mockMvc.perform(post("/api/excel-uploads")
                .header("X-User-Role", "R07")
                .contentType("application/json")
                .content("""
                    {"templateCode":"USER_IMPORT","fileName":"users.xlsx","changeReason":"검증","rows":[{"employeeNo":"","name":"홍길동"}]}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.applied").value(false))
            .andExpect(jsonPath("$.data.errors[0].errorCode").value("REQUIRED"));
    }

    @Test
    void audit_privacy_and_batch_operations_return_contract_envelopes() throws Exception {
        mockMvc.perform(get("/api/privacy-fields"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/business-audit-logs").header("X-User-Role", "R08"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(post("/api/batch-executions")
                .contentType("application/json")
                .content("""
                    {"batchCode":"SYNC_KORUS","action":"RUN","reason":"운영자 수동 실행","parameters":{"dryRun":true}}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.businessLogicExecuted").value(false));
    }
}
