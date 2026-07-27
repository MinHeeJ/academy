package kr.ac.knue.common.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.util.LinkedHashMap;
import java.util.Map;

public record CommandRequest(@NotNull @NotEmpty Map<String, Object> values, String reason) {
    public CommandRequest {
        values = values == null ? new LinkedHashMap<>() : values;
    }
}
