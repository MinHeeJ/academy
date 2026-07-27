package kr.ac.knue.performance.common.domain;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record BatchExecutionRequest(@NotBlank String batchCode, @NotBlank String action, @NotBlank String reason, Map<String,Object> parameters) {}
