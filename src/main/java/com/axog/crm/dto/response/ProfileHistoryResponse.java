package com.axog.crm.dto.response;

import com.axog.crm.entity.ProfileHistory;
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
public class ProfileHistoryResponse {

    private Long id;
    private Long contractorId;
    private String contractorName;
    private Long profileEditRequestId;
    private Map<String, Object> profileSnapshot;
    private String profileSnapshotRaw;
    private String changedBy;
    private LocalDateTime createdAt;

    public static ProfileHistoryResponse from(ProfileHistory h, ObjectMapper mapper) {
        if (h == null) return null;
        Map<String, Object> snapshotMap = Collections.emptyMap();
        if (mapper != null && h.getProfileSnapshot() != null) {
            try {
                snapshotMap = mapper.readValue(h.getProfileSnapshot(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception ignored) {}
        }
        String name = h.getContractor() != null ? h.getContractor().getContractorName() : null;
        if (name == null && snapshotMap.containsKey("contractorName")) {
            name = String.valueOf(snapshotMap.get("contractorName"));
        }

        return ProfileHistoryResponse.builder()
                .id(h.getId())
                .contractorId(h.getContractorId())
                .contractorName(name)
                .profileEditRequestId(h.getProfileEditRequestId())
                .profileSnapshot(snapshotMap)
                .profileSnapshotRaw(h.getProfileSnapshot())
                .changedBy(h.getChangedBy())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
