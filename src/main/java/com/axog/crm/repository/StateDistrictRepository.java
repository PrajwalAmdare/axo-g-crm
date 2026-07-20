package com.axog.crm.repository;

import com.axog.crm.entity.StateDistrict;
import com.axog.crm.dto.response.StateResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StateDistrictRepository extends JpaRepository<StateDistrict, Long> {

    // Get distinct states
    @Query("SELECT DISTINCT new com.axog.crm.dto.response.StateResponse(s.stateId, s.stateName) FROM StateDistrict s")
    List<StateResponse> findAllStates();

    // Get districts by stateId
    List<StateDistrict> findByStateId(Long stateId);

    // Get districts by state name
    List<StateDistrict> findByStateNameIgnoreCase(String stateName);
}
