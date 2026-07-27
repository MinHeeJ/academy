package kr.ac.knue.performance.common.domain;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record FeatureMutationRequest(@NotBlank String businessId, @NotBlank String title, String status, @NotBlank String changeReason, Map<String,Object> payload) {}
