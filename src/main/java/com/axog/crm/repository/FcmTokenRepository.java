package com.axog.crm.repository;

import com.axog.crm.entity.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    List<FcmToken> findByContractorIdAndIsActiveTrue(Long contractorId);

    List<FcmToken> findAllByIsActiveTrue();

    Optional<FcmToken> findByContractorIdAndDeviceId(
            Long contractorId, String deviceId);

    @Modifying
    @Query("UPDATE FcmToken t SET t.isActive = false " +
            "WHERE t.contractor.id = :contractorId")
    void deactivateAllForContractor(@Param("contractorId") Long contractorId);

    @Modifying
    @Query("UPDATE FcmToken t SET t.isActive = false " +
            "WHERE (t.fcmToken = :token OR (t.deviceId = :deviceId AND :deviceId != 'unknown' AND :deviceId IS NOT NULL)) " +
            "AND t.contractor.id != :contractorId")
    void deactivateOtherContractorsTokens(@Param("token") String token, 
                                          @Param("deviceId") String deviceId, 
                                          @Param("contractorId") Long contractorId);
}
