package com.axog.crm;

import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.SmartMatchingEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class SmartMatchingDistanceFirstTest {

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    private Lead leadPune;

    @BeforeEach
    public void setup() {
        // Lead at Swargate: 18.5018, 73.8580
        leadPune = new Lead();
        leadPune.setCustomerName("Ramesh Patil");
        leadPune.setMobile("9888111222");
        leadPune.setAddress("Swargate");
        leadPune.setPincode("411042");
        leadPune.setDistrict("TestDistFirst");
        leadPune.setState("Maharashtra");
        leadPune.setConstructionWork("Civil");
        leadPune.setStatus(LeadStatus.PENDING);
        leadPune.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        leadPune.setLatitude(new BigDecimal("18.5018"));
        leadPune.setLongitude(new BigDecimal("73.8580"));
        leadPune.setCreatedBy("admin");
        leadPune = leadRepo.save(leadPune);
    }

    @Test
    @DisplayName("Distance First Preference: Closer contractor with Copper tier ranks ABOVE farther contractor with Diamond tier")
    public void testDistanceFirstPreferenceOverPackageTier() {
        // Contractor 1: Shivaji Nagar (~3.6 km), Plan: COPPER
        Contractor cCloseCopper = new Contractor();
        cCloseCopper.setContractorName("Close Copper Contractor");
        cCloseCopper.setFirmName("Close Infra");
        cCloseCopper.setMobile("9888000101");
        cCloseCopper.setAltMobile("9888000102");
        cCloseCopper.setPincode("411005");
        cCloseCopper.setDistrict("TestDistFirst");
        cCloseCopper.setState("Maharashtra");
        cCloseCopper.setStatus(ContractorStatus.ACTIVE);
        cCloseCopper.setPackagePlan(PackagePlan.COPPER);
        cCloseCopper.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cCloseCopper.setWorkCategories("Civil");
        cCloseCopper.setGrade(3);
        cCloseCopper.setLatitude(new BigDecimal("18.5314"));
        cCloseCopper.setLongitude(new BigDecimal("73.8446"));
        cCloseCopper.setIsLazy(false);
        cCloseCopper = contractorRepo.save(cCloseCopper);

        // Contractor 2: Hinjewadi (~16.2 km), Plan: DIAMOND
        Contractor cFarDiamond = new Contractor();
        cFarDiamond.setContractorName("Far Diamond Contractor");
        cFarDiamond.setFirmName("Far Infra");
        cFarDiamond.setMobile("9888000103");
        cFarDiamond.setAltMobile("9888000104");
        cFarDiamond.setPincode("411057");
        cFarDiamond.setDistrict("TestDistFirst");
        cFarDiamond.setState("Maharashtra");
        cFarDiamond.setStatus(ContractorStatus.ACTIVE);
        cFarDiamond.setPackagePlan(PackagePlan.DIAMOND);
        cFarDiamond.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cFarDiamond.setWorkCategories("Civil");
        cFarDiamond.setGrade(5);
        cFarDiamond.setLatitude(new BigDecimal("18.5912"));
        cFarDiamond.setLongitude(new BigDecimal("73.7389"));
        cFarDiamond.setIsLazy(false);
        cFarDiamond = contractorRepo.save(cFarDiamond);

        List<MatchedContractorResponse> result = matchingEngine.getMatchedContractors(leadPune.getId(), "ACTIVE");

        assertNotNull(result);
        assertTrue(result.size() >= 2);

        int posClose = -1;
        int posFar = -1;
        for (int i = 0; i < result.size(); i++) {
            if (result.get(i).getId().equals(cCloseCopper.getId())) posClose = i;
            if (result.get(i).getId().equals(cFarDiamond.getId())) posFar = i;
        }

        assertTrue(posClose != -1, "Close Copper contractor must be found in matching results");
        assertTrue(posFar != -1, "Far Diamond contractor must be found in matching results");

        // The closer contractor MUST rank before the farther contractor
        assertTrue(posClose < posFar,
                "Expected Close contractor (pos " + posClose + ") to be ranked BEFORE Far Diamond contractor (pos " + posFar + ")");
    }

    @Test
    @DisplayName("Tie-Breaker: When distance is the same, Package Tier (Diamond > Silver) determines ranking")
    public void testSameDistancePackageTierTieBreaker() {
        // Contractor A: Diamond, same coordinates (18.5200, 73.8500)
        Contractor cDiamond = new Contractor();
        cDiamond.setContractorName("Equidistant Diamond");
        cDiamond.setMobile("9888000201");
        cDiamond.setAltMobile("9888000202");
        cDiamond.setPincode("411030");
        cDiamond.setDistrict("TestDistFirst");
        cDiamond.setState("Maharashtra");
        cDiamond.setStatus(ContractorStatus.ACTIVE);
        cDiamond.setPackagePlan(PackagePlan.DIAMOND);
        cDiamond.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cDiamond.setWorkCategories("Civil");
        cDiamond.setGrade(4);
        cDiamond.setLatitude(new BigDecimal("18.5200"));
        cDiamond.setLongitude(new BigDecimal("73.8500"));
        cDiamond.setIsLazy(false);
        cDiamond = contractorRepo.save(cDiamond);

        // Contractor B: Silver, exact same coordinates (18.5200, 73.8500)
        Contractor cSilver = new Contractor();
        cSilver.setContractorName("Equidistant Silver");
        cSilver.setMobile("9888000203");
        cSilver.setAltMobile("9888000204");
        cSilver.setPincode("411030");
        cSilver.setDistrict("TestDistFirst");
        cSilver.setState("Maharashtra");
        cSilver.setStatus(ContractorStatus.ACTIVE);
        cSilver.setPackagePlan(PackagePlan.SILVER);
        cSilver.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cSilver.setWorkCategories("Civil");
        cSilver.setGrade(4);
        cSilver.setLatitude(new BigDecimal("18.5200"));
        cSilver.setLongitude(new BigDecimal("73.8500"));
        cSilver.setIsLazy(false);
        cSilver = contractorRepo.save(cSilver);

        List<MatchedContractorResponse> result = matchingEngine.getMatchedContractors(leadPune.getId(), "ACTIVE");

        int posDiamond = -1;
        int posSilver = -1;
        for (int i = 0; i < result.size(); i++) {
            if (result.get(i).getId().equals(cDiamond.getId())) posDiamond = i;
            if (result.get(i).getId().equals(cSilver.getId())) posSilver = i;
        }

        assertTrue(posDiamond != -1 && posSilver != -1);
        assertTrue(posDiamond < posSilver,
                "When distance is identical, Diamond tier must rank before Silver tier");
    }

    @Test
    @DisplayName("Lazy Profile: Active non-lazy contractor ranks ABOVE lazy contractor even if lazy is closer")
    public void testNonLazyRanksAboveLazyEvenIfCloser() {
        // Contractor Lazy: Very close (0.5 km) but isLazy = true
        Contractor cLazy = new Contractor();
        cLazy.setContractorName("Lazy Nearby Contractor");
        cLazy.setMobile("9888000301");
        cLazy.setAltMobile("9888000302");
        cLazy.setPincode("411042");
        cLazy.setDistrict("TestDistFirst");
        cLazy.setState("Maharashtra");
        cLazy.setStatus(ContractorStatus.ACTIVE);
        cLazy.setPackagePlan(PackagePlan.DIAMOND);
        cLazy.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cLazy.setLatitude(new BigDecimal("18.5030"));
        cLazy.setLongitude(new BigDecimal("73.8590"));
        cLazy.setIsLazy(true);
        cLazy = contractorRepo.save(cLazy);

        // Contractor Active: 5 km away, isLazy = false
        Contractor cActive = new Contractor();
        cActive.setContractorName("Active Farther Contractor");
        cActive.setMobile("9888000303");
        cActive.setAltMobile("9888000304");
        cActive.setPincode("411004");
        cActive.setDistrict("TestDistFirst");
        cActive.setState("Maharashtra");
        cActive.setStatus(ContractorStatus.ACTIVE);
        cActive.setPackagePlan(PackagePlan.COPPER);
        cActive.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cActive.setLatitude(new BigDecimal("18.5180"));
        cActive.setLongitude(new BigDecimal("73.8340"));
        cActive.setIsLazy(false);
        cActive = contractorRepo.save(cActive);

        List<MatchedContractorResponse> result = matchingEngine.getMatchedContractors(leadPune.getId(), null);

        int posLazy = -1;
        int posActive = -1;
        for (int i = 0; i < result.size(); i++) {
            if (result.get(i).getId().equals(cLazy.getId())) posLazy = i;
            if (result.get(i).getId().equals(cActive.getId())) posActive = i;
        }

        assertTrue(posLazy != -1 && posActive != -1);
        assertTrue(posActive < posLazy,
                "Active non-lazy contractor must rank BEFORE lazy contractor regardless of distance");
    }

    @Test
    @DisplayName("Work Category Match: Gives 0 points (matching vs non-matching work category produce identical score)")
    public void testWorkCategoryMatchGivesZeroPoints() {
        // Contractor A: matches lead's work category ("Civil")
        Contractor cMatchingWork = new Contractor();
        cMatchingWork.setContractorName("Matching Work Contractor");
        cMatchingWork.setMobile("9888000401");
        cMatchingWork.setAltMobile("9888000402");
        cMatchingWork.setPincode("411030");
        cMatchingWork.setDistrict("TestDistFirst");
        cMatchingWork.setState("Maharashtra");
        cMatchingWork.setStatus(ContractorStatus.ACTIVE);
        cMatchingWork.setPackagePlan(PackagePlan.GOLDEN);
        cMatchingWork.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cMatchingWork.setWorkCategories("Civil");
        cMatchingWork.setGrade(4);
        cMatchingWork.setLatitude(new BigDecimal("18.5200"));
        cMatchingWork.setLongitude(new BigDecimal("73.8500"));
        cMatchingWork.setIsLazy(false);
        cMatchingWork = contractorRepo.save(cMatchingWork);

        // Contractor B: different work category ("Painting"), identical in every other attribute
        Contractor cOtherWork = new Contractor();
        cOtherWork.setContractorName("Other Work Contractor");
        cOtherWork.setMobile("9888000403");
        cOtherWork.setAltMobile("9888000404");
        cOtherWork.setPincode("411030");
        cOtherWork.setDistrict("TestDistFirst");
        cOtherWork.setState("Maharashtra");
        cOtherWork.setStatus(ContractorStatus.ACTIVE);
        cOtherWork.setPackagePlan(PackagePlan.GOLDEN);
        cOtherWork.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cOtherWork.setWorkCategories("Painting");
        cOtherWork.setGrade(4);
        cOtherWork.setLatitude(new BigDecimal("18.5200"));
        cOtherWork.setLongitude(new BigDecimal("73.8500"));
        cOtherWork.setIsLazy(false);
        cOtherWork = contractorRepo.save(cOtherWork);

        List<SmartMatchingEngine.ScoredContractor> scored = matchingEngine.matchAndScore(
                leadPune.getPincode(), leadPune.getDistrict(), leadPune.getConstructionWork(),
                leadPune.getLatitude().doubleValue(), leadPune.getLongitude().doubleValue(), "ACTIVE", 10);

        final Long matchId = cMatchingWork.getId();
        final Long otherId = cOtherWork.getId();

        SmartMatchingEngine.ScoredContractor sMatch = scored.stream()
                .filter(s -> s.contractor.getId().equals(matchId))
                .findFirst().orElseThrow(AssertionError::new);
        SmartMatchingEngine.ScoredContractor sOther = scored.stream()
                .filter(s -> s.contractor.getId().equals(otherId))
                .findFirst().orElseThrow(AssertionError::new);

        assertEquals(sMatch.getTotalScore(), sOther.getTotalScore(), 0.001,
                "Work category match must contribute 0 points to matching score");

        List<MatchedContractorResponse> responses = matchingEngine.getMatchedContractors(leadPune.getId(), "ACTIVE");
        MatchedContractorResponse rMatch = responses.stream()
                .filter(r -> r.getId().equals(matchId))
                .findFirst().orElseThrow(AssertionError::new);
        MatchedContractorResponse rOther = responses.stream()
                .filter(r -> r.getId().equals(otherId))
                .findFirst().orElseThrow(AssertionError::new);

        assertEquals(rMatch.getMatchScore(), rOther.getMatchScore(),
                "Work category match must not change displayed matchScore percentage");
    }
}
