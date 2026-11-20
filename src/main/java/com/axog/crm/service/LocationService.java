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
        if (list != null) {
            list.forEach(d -> {
                if (d.getDistrictName() != null) {
                    d.setDistrictName(com.axog.crm.util.AddressSanitizer.cleanDistrictName(d.getDistrictName()));
                }
            });
        }
        return list;
    }
}
