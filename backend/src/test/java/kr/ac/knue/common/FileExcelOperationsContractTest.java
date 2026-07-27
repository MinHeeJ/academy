package kr.ac.knue.common;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import kr.ac.knue.common.api.PageResponse;
import kr.ac.knue.common.service.AuthService;
import kr.ac.knue.common.service.CommonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
class FileExcelOperationsContractTest {
    @Autowired MockMvc mvc;
    @MockBean CommonService commonService;
    @MockBean AuthService authService;
    private final Cookie session = new Cookie("ACADEMY_SESSION", "test-session");

    @Test
    void attachmentUploadListAndDeleteContractsUsePermissionAndReason() throws Exception {
        when(commonService.list(eq("attachments"), isNull(), eq(0), eq(20))).thenReturn(new PageResponse(List.of(Map.of("originalName", "증빙.pdf", "scanStatus", "CLEAN")), 0, 20, 1));
        when(commonService.handle(anyString(), any(), any(), any())).thenReturn(Map.of("accepted", true));
        mvc.perform(get("/api/files/attachments").cookie(session)).andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].scanStatus").value("CLEAN"));
        mvc.perform(post("/api/files/attachments").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"businessCode\":\"COMMON\",\"businessKey\":\"A-1\",\"originalName\":\"증빙.pdf\",\"fileSize\":\"10\"},\"reason\":\"업로드\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accepted").value(true));
        mvc.perform(delete("/api/files/attachments/aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"reason\":\"오등록\"},\"reason\":\"오등록\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void excelUploadWithErrorRowsReturnsRejectedSideEffectEnvelope() throws Exception {
        when(commonService.handle(eq("uploadExcel"), isNull(), any(), any())).thenReturn(Map.of("accepted", true, "status", "REJECTED"));
        mvc.perform(post("/api/excel/uploads").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"templateCode\":\"USR\",\"originalName\":\"users.xlsx\",\"totalRows\":\"3\",\"errorRows\":\"1\",\"errorSummary\":\"필수값 누락\"},\"reason\":\"검증\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("REJECTED"));
    }

    @Test
    void excelDownloadAndUploadResultRoutesRenderContract() throws Exception {
        when(commonService.handle(eq("createExcelDownload"), isNull(), any(), any())).thenReturn(Map.of("accepted", true));
        when(commonService.list(eq("uploads"), eq("upload-1"), eq(0), eq(1))).thenReturn(new PageResponse(List.of(Map.of("uploadId", "upload-1", "status", "VALIDATED")), 0, 1, 1));
        mvc.perform(post("/api/excel/downloads").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"values\":{\"downloadType\":\"AUDIT\",\"fileName\":\"audit.xlsx\"}}"))
            .andExpect(status().isOk());
        mvc.perform(get("/api/excel/uploads/upload-1").cookie(session)).andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].status").value("VALIDATED"));
    }
}
