package com.axog.crm.service;

import com.axog.crm.dto.response.StateResponse;
import com.axog.crm.entity.StateDistrict;
import com.axog.crm.repository.StateDistrictRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final StateDistrictRepository repository;

    public List<StateResponse> getAllStates() {
        return repository.findAllStates();
    }

    public List<StateDistrict> getDistrictsByState(Long stateId) {
        List<StateDistrict> list = repository.findByStateId(stateId);
        if (list == null) {
            return java.util.Collections.emptyList();
        }
        java.util.Map<String, StateDistrict> deduped = new java.util.LinkedHashMap<>();
        for (StateDistrict d : list) {
            if (d.getDistrictName() != null) {
                String clean = com.axog.crm.util.AddressSanitizer.cleanDistrictName(d.getDistrictName());
                d.setDistrictName(clean);
                if (clean != null && !clean.isEmpty()) {
                    deduped.putIfAbsent(clean.toLowerCase(), d);
                }
            }
        }
        return new java.util.ArrayList<>(deduped.values());
    }
}
