package com.axog.crm.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class AssignDistrictsRequest {
    private List<String> districts; // ["Nagpur", "Wardha"]
    private List<String> states; // ["Maharashtra"]
}
