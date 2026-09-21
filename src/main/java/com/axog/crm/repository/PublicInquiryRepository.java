package com.axog.crm.repository;

import com.axog.crm.entity.PublicInquiry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PublicInquiryRepository
        extends JpaRepository<PublicInquiry, Long> {

    @Query("SELECT i FROM PublicInquiry i WHERE " +
            "(:status IS NULL OR i.status = :status) AND " +
            "(:pincode IS NULL OR i.pincode = :pincode)")
    Page<PublicInquiry> findWithFilters(
            @Param("status") String status,
            @Param("pincode") String pincode,
            Pageable pageable);

    long countByStatus(String status);
}
