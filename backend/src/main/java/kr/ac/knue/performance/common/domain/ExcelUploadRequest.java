package kr.ac.knue.performance.common.domain;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

public record ExcelUploadRequest(@NotBlank String templateCode, @NotBlank String fileName, List<Map<String,Object>> rows, @NotBlank String changeReason) {}
