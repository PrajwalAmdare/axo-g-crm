package com.axog.crm.repository;

import com.axog.crm.entity.SubscriptionPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionPackageRepository extends JpaRepository<SubscriptionPackage, Long> {
    List<SubscriptionPackage> findByDistrictOrDistrict(String district, String all);
    List<SubscriptionPackage> findByIsActiveTrue();
    List<SubscriptionPackage> findByDistrictInAndIsActiveTrue(java.util.Collection<String> districts);
    List<SubscriptionPackage> findByStateInAndDistrictInAndIsActiveTrue(java.util.Collection<String> states, java.util.Collection<String> districts);
    List<SubscriptionPackage> findByStateInAndDistrictIn(java.util.Collection<String> states, java.util.Collection<String> districts);
    List<SubscriptionPackage> findByStateIn(java.util.Collection<String> states);
    List<SubscriptionPackage> findByDistrictIn(java.util.Collection<String> districts);

    @org.springframework.data.jpa.repository.Query("SELECT p FROM SubscriptionPackage p WHERE (LOWER(TRIM(p.state)) = LOWER(TRIM(:state)) OR p.state = 'ALL') AND (LOWER(TRIM(p.district)) = LOWER(TRIM(:district)) OR p.district = 'ALL') AND p.isActive = true")
    List<SubscriptionPackage> findPackagesByLocation(@org.springframework.data.repository.query.Param("state") String state, @org.springframework.data.repository.query.Param("district") String district);

    boolean existsByPackageNameAndDistrict(String packageName, String district);
}
