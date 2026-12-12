package com.axog.crm.dto.request;

import com.axog.crm.enums.ExcelExportType;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class ExcelExportRequestCreateDto {

    @NotNull(message = "exportType is required")
    private ExcelExportType exportType;

    private String exportVariant; // e.g., "DEFAULT", "FULL", "IMP"

    private Map<String, String> filters = new LinkedHashMap<>();
}
