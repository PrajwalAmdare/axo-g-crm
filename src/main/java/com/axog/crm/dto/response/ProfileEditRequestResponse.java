package com.axog.crm.dto.response;

import com.axog.crm.entity.ProfileEditRequest;
import com.axog.crm.enums.ProfileEditStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEditRequestResponse {

    private Long id;
    private Long contractorId;
    private String contractorName;
    private Map<String, Object> oldData;
    private Map<String, Object> newData;
    private String oldDataRaw;
    private String newDataRaw;
    private ProfileEditStatus status;
    private LocalDateTime createdAt;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String rejectionReason;

    public static ProfileEditRequestResponse from(ProfileEditRequest r, ObjectMapper mapper) {
        if (r == null) return null;
        Map<String, Object> oldMap = Collections.emptyMap();
        Map<String, Object> newMap = Collections.emptyMap();
        if (mapper != null) {
            try {
                if (r.getOldData() != null) {
                    oldMap = mapper.readValue(r.getOldData(), new TypeReference<Map<String, Object>>() {});
                }
            } catch (Exception ignored) {}
            try {
                if (r.getNewData() != null) {
                    newMap = mapper.readValue(r.getNewData(), new TypeReference<Map<String, Object>>() {});
                }
            } catch (Exception ignored) {}
        }

        String name = r.getContractor() != null ? r.getContractor().getContractorName() : null;
        if (name == null && oldMap.containsKey("contractorName")) {
            name = String.valueOf(oldMap.get("contractorName"));
        }

        return ProfileEditRequestResponse.builder()
                .id(r.getId())
                .contractorId(r.getContractorId())
                .contractorName(name)
                .oldData(oldMap)
                .newData(newMap)
                .oldDataRaw(r.getOldData())
                .newDataRaw(r.getNewData())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .reviewedBy(r.getReviewedBy())
                .reviewedAt(r.getReviewedAt())
                .rejectionReason(r.getRejectionReason())
                .build();
    }
}
