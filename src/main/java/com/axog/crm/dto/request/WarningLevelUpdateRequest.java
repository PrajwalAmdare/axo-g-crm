package com.axog.crm.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarningLevelUpdateRequest {

    @NotNull(message = "warningLevel is required")
    @Min(value = 0, message = "warningLevel must be between 0 and 3")
    @Max(value = 3, message = "warningLevel must be between 0 and 3")
    @JsonProperty("warningLevel")
    @JsonAlias({"warning_level", "level"})
    private Integer warningLevel;

    private String reason; // optional audit note
}
