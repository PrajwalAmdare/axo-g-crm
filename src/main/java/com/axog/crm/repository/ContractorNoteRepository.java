package com.axog.crm.repository;

import com.axog.crm.entity.ContractorNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractorNoteRepository extends JpaRepository<ContractorNote, Long> {

    @Query(value = "SELECT * FROM contractor_notes n WHERE n.target_districts IS NULL OR n.target_districts = 'ALL' OR FIND_IN_SET(:district, n.target_districts) > 0 ORDER BY n.created_at DESC", nativeQuery = true)
    List<ContractorNote> findByDistrict(@Param("district") String district);

    List<ContractorNote> findAllByOrderByCreatedAtDesc();
}
