package com.axog.crm.repository;

import com.axog.crm.entity.ProfileEditRequest;
import com.axog.crm.enums.ProfileEditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileEditRequestRepository extends JpaRepository<ProfileEditRequest, Long> {

    List<ProfileEditRequest> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    Optional<ProfileEditRequest> findFirstByContractorIdAndStatusOrderByCreatedAtDesc(Long contractorId, ProfileEditStatus status);

    @Query("SELECT r FROM ProfileEditRequest r WHERE " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:contractorId IS NULL OR r.contractorId = :contractorId) " +
           "ORDER BY r.createdAt DESC")
    Page<ProfileEditRequest> findWithFilters(@Param("status") ProfileEditStatus status,
                                            @Param("contractorId") Long contractorId,
                                            Pageable pageable);

    long countByStatus(ProfileEditStatus status);
}
