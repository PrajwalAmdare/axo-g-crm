package com.axog.crm;

import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.LeadService;
import com.axog.crm.util.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class LeadDistanceCalculationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadAssignmentRepository assignmentRepo;

    @Autowired
    private LeadService leadService;

    private Lead leadNagpur;
    private Contractor contractorNagpur;
    private Contractor contractorWardha;

    @BeforeEach
    public void setup() {
        // Lead at Nagpur Zero Mile: 21.1498, 79.0806
        leadNagpur = new Lead();
        leadNagpur.setCustomerName("Sunil Verma");
        leadNagpur.setMobile("9888123456");
        leadNagpur.setAddress("Zero Mile, Civil Lines");
        leadNagpur.setDistrict("Nagpur");
        leadNagpur.setState("Maharashtra");
        leadNagpur.setStatus(LeadStatus.PENDING);
        leadNagpur.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        leadNagpur.setLatitude(new BigDecimal("21.14980000"));
        leadNagpur.setLongitude(new BigDecimal("79.08060000"));
        leadNagpur.setCreatedBy("admin");
        leadNagpur = leadRepo.save(leadNagpur);

        // Contractor at Sitabuldi, Nagpur: 21.1463, 79.0863 (~0.7 km away)
        contractorNagpur = new Contractor();
        contractorNagpur.setContractorName("Sitabuldi Builders");
        contractorNagpur.setFirmName("Sitabuldi Infra");
        contractorNagpur.setMobile("9977001122");
        contractorNagpur.setAltMobile("9977001123");
        contractorNagpur.setPincode("440001");
        contractorNagpur.setDistrict("Nagpur");
        contractorNagpur.setState("Maharashtra");
        contractorNagpur.setStatus(ContractorStatus.ACTIVE);
        contractorNagpur.setPackagePlan(PackagePlan.GOLDEN);
        contractorNagpur.setSubscriptionStart(LocalDate.now().minusDays(1));
        contractorNagpur.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        contractorNagpur.setLatitude(new BigDecimal("21.1463000"));
        contractorNagpur.setLongitude(new BigDecimal("79.0863000"));
        contractorNagpur = contractorRepo.save(contractorNagpur);

        // Contractor at Wardha city: 20.7453, 78.6022 (~67.2 km away)
        contractorWardha = new Contractor();
        contractorWardha.setContractorName("Wardha Constructions");
        contractorWardha.setFirmName("Wardha Infra");
        contractorWardha.setMobile("9977001133");
        contractorWardha.setAltMobile("9977001134");
        contractorWardha.setPincode("442001");
        contractorWardha.setDistrict("Wardha");
        contractorWardha.setState("Maharashtra");
        contractorWardha.setStatus(ContractorStatus.ACTIVE);
        contractorWardha.setPackagePlan(PackagePlan.GOLDEN);
        contractorWardha.setSubscriptionStart(LocalDate.now().minusDays(1));
        contractorWardha.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        contractorWardha.setLatitude(new BigDecimal("20.7453000"));
        contractorWardha.setLongitude(new BigDecimal("78.6022000"));
        contractorWardha = contractorRepo.save(contractorWardha);
    }

    // ─────────────────────────────────────────────────────────────
    // 1. Pure Unit Tests for Known Coordinates & Haversine Formula
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Haversine: Same coordinates return 0.0 km")
    public void testDistanceSameCoordinates() {
        Double distance = DistanceCalculator.calculateDistanceKm(21.1458, 79.0882, 21.1458, 79.0882);
        assertNotNull(distance);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    @DisplayName("Haversine: Nagpur Zero Mile to Sitabuldi Fort (~0.7 km)")
    public void testDistanceNagpurZeroMileToSitabuldi() {
        // Zero Mile: 21.1498, 79.0806
        // Sitabuldi: 21.1463, 79.0863
        Double distance = DistanceCalculator.calculateDistanceKm(21.1498, 79.0806, 21.1463, 79.0863);
        assertNotNull(distance);
        assertEquals(0.7, distance, 0.1, "Distance should be approximately 0.7 km");
    }

    @Test
    @DisplayName("Haversine: Mumbai Gateway of India to Pune Shaniwar Wada (~116.4 km)")
    public void testDistanceMumbaiToPune() {
        // Gateway of India: 18.9220, 72.8347
        // Shaniwar Wada, Pune: 18.5196, 73.8553
        Double distance = DistanceCalculator.calculateDistanceKm(18.9220, 72.8347, 18.5196, 73.8553);
        assertNotNull(distance);
        assertEquals(116.4, distance, 0.5, "Distance between Mumbai and Pune should be ~116.4 km");
    }

    @Test
    @DisplayName("Haversine: Paris Eiffel Tower to London Greenwich (~333.8 km)")
    public void testDistanceParisToLondon() {
        // Eiffel Tower: 48.8584, 2.2945
        // Greenwich: 51.4769, 0.0005
        Double distance = DistanceCalculator.calculateDistanceKm(48.8584, 2.2945, 51.4769, 0.0005);
        assertNotNull(distance);
        assertEquals(333.8, distance, 0.5, "Distance Paris to London should be ~333.8 km");
    }

    @Test
    @DisplayName("Haversine: North Pole to South Pole (~20015.1 km)")
    public void testDistancePoles() {
        Double distance = DistanceCalculator.calculateDistanceKm(90.0, 0.0, -90.0, 0.0);
        assertNotNull(distance);
        assertEquals(20015.1, distance, 1.0, "Pole to pole distance should be ~20015 km");
    }

    // ─────────────────────────────────────────────────────────────
    // 2. Validation & Edge Cases: Missing / Invalid Coordinates -> Return NULL
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Distance returns null when any coordinate is null")
    public void testDistanceWithNullCoordinates() {
        assertNull(DistanceCalculator.calculateDistanceKm((Double) null, 79.0806, 21.1463, 79.0863));
        assertNull(DistanceCalculator.calculateDistanceKm(21.1498, (Double) null, 21.1463, 79.0863));
        assertNull(DistanceCalculator.calculateDistanceKm(21.1498, 79.0806, (Double) null, 79.0863));
        assertNull(DistanceCalculator.calculateDistanceKm(21.1498, 79.0806, 21.1463, (Double) null));
    }

    @Test
    @DisplayName("Distance returns null for Null Island (0.0, 0.0)")
    public void testDistanceNullIslandRejected() {
        // Both (0,0) or either coordinate (0,0) must return null, avoiding bogus 7000+ km distances
        assertNull(DistanceCalculator.calculateDistanceKm(0.0, 0.0, 21.1463, 79.0863));
        assertNull(DistanceCalculator.calculateDistanceKm(21.1498, 79.0806, 0.0, 0.0));
        assertNull(DistanceCalculator.calculateDistanceKm(0.0, 0.0, 0.0, 0.0));
    }

    @Test
    @DisplayName("Distance returns null for out-of-bounds latitude/longitude")
    public void testDistanceOutOfBoundsCoordinates() {
        // Latitude > 90 or < -90
        assertNull(DistanceCalculator.calculateDistanceKm(95.0, 79.0, 21.0, 79.0));
        assertNull(DistanceCalculator.calculateDistanceKm(-95.0, 79.0, 21.0, 79.0));
        // Longitude > 180 or < -180
        assertNull(DistanceCalculator.calculateDistanceKm(21.0, 185.0, 21.0, 79.0));
        assertNull(DistanceCalculator.calculateDistanceKm(21.0, -185.0, 21.0, 79.0));
    }

    @Test
    @DisplayName("Distance returns null for NaN or Infinite coordinates")
    public void testDistanceNaNOrInfinity() {
        assertNull(DistanceCalculator.calculateDistanceKm(Double.NaN, 79.0, 21.0, 79.0));
        assertNull(DistanceCalculator.calculateDistanceKm(21.0, Double.POSITIVE_INFINITY, 21.0, 79.0));
    }

    @Test
    @DisplayName("Distance between Lead and Contractor entities with missing coordinates returns null")
    public void testDistanceEntityNullCases() {
        assertNull(DistanceCalculator.calculateDistanceKm((Lead) null, contractorNagpur));
        assertNull(DistanceCalculator.calculateDistanceKm(leadNagpur, (Contractor) null));

        Lead missingCoordsLead = new Lead();
        missingCoordsLead.setLatitude(null);
        missingCoordsLead.setLongitude(null);
        assertNull(DistanceCalculator.calculateDistanceKm(missingCoordsLead, contractorNagpur));

        Contractor missingCoordsContractor = new Contractor();
        missingCoordsContractor.setLatitude(null);
        missingCoordsContractor.setLongitude(null);
        assertNull(DistanceCalculator.calculateDistanceKm(leadNagpur, missingCoordsContractor));
    }

    // ─────────────────────────────────────────────────────────────
    // 3. Formatting & Decimal Rounding Verification
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Distance is rounded to exactly 1 decimal place")
    public void testDistanceRoundingToOneDecimal() {
        // 21.1498, 79.0806 to 21.1463, 79.0863 computes raw ~0.701...
        Double distance = DistanceCalculator.calculateDistanceKm(21.1498, 79.0806, 21.1463, 79.0863);
        assertNotNull(distance);
        String strVal = distance.toString();
        int decimalIndex = strVal.indexOf('.');
        assertTrue(decimalIndex != -1 && strVal.length() - decimalIndex - 1 <= 1,
                "Distance should have at most 1 decimal place: " + strVal);
        assertEquals(0.7, distance);
    }

    @Test
    @DisplayName("Distance text formatting")
    public void testDistanceTextFormat() {
        assertEquals("0.7 km away", DistanceCalculator.formatDistanceText(0.7));
        assertEquals("67.2 km away", DistanceCalculator.formatDistanceText(67.2));
        assertNull(DistanceCalculator.formatDistanceText(null));
    }

    // ─────────────────────────────────────────────────────────────
    // 4. LeadAssignment / AssignmentResponse Contract Tests
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("AssignmentResponse computes numeric distanceKm and distanceText from live coordinates")
    public void testAssignmentResponseDistanceCalculation() {
        LeadAssignment assignment = new LeadAssignment();
        assignment.setId(101L);
        assignment.setLead(leadNagpur);
        assignment.setContractor(contractorNagpur);
        assignment.setStatus(AssignmentStatus.SENT);
        assignment.setCreatedAt(LocalDateTime.now());

        AssignmentResponse resp = AssignmentResponse.from(assignment, false);

        assertNotNull(resp.getDistanceKm(), "distanceKm must not be null for valid coordinates");
        assertEquals(0.7, resp.getDistanceKm(), 0.01);
        assertEquals("0.7 km away", resp.getDistanceText());
    }

    @Test
    @DisplayName("AssignmentResponse sets null distanceKm when live coordinates are missing")
    public void testAssignmentResponseMissingCoordinatesSetsNull() {
        Lead leadNoCoords = new Lead();
        leadNoCoords.setId(999L);
        leadNoCoords.setCustomerName("No Coords");
        leadNoCoords.setLatitude(null);
        leadNoCoords.setLongitude(null);

        LeadAssignment assignment = new LeadAssignment();
        assignment.setId(102L);
        assignment.setLead(leadNoCoords);
        assignment.setContractor(contractorNagpur);
        assignment.setStatus(AssignmentStatus.SENT);
        assignment.setCreatedAt(LocalDateTime.now());

        AssignmentResponse resp = AssignmentResponse.from(assignment, false);

        assertNull(resp.getDistanceKm(), "distanceKm must be null when lead latitude/longitude is missing");
        assertNull(resp.getDistanceText(), "distanceText must be null when distanceKm is null");
    }

    // ─────────────────────────────────────────────────────────────
    // 5. LeadService & REST API Contract Integration Tests
    // ─────────────────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("LeadService.getLeadById with contractorId returns computed distanceKm")
    public void testLeadServiceGetLeadByIdWithContractor() {
        LeadResponse resp = leadService.getLeadById(leadNagpur.getId(), contractorNagpur.getId());
        assertNotNull(resp);
        assertEquals(0.7, resp.getDistanceKm(), 0.01);
        assertEquals("0.7 km away", resp.getDistanceText());

        LeadResponse respWardha = leadService.getLeadById(leadNagpur.getId(), contractorWardha.getId());
        assertNotNull(respWardha);
        assertEquals(67.0, respWardha.getDistanceKm(), 0.01);
        assertEquals("67.0 km away", respWardha.getDistanceText());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin API: GET /api/admin/leads/{id} returns distanceKm in JSON contract")
    public void testAdminLeadDetailApiContract() throws Exception {
        // Create an assignment for leadNagpur with contractorNagpur
        LeadAssignment assignment = new LeadAssignment();
        assignment.setLead(leadNagpur);
        assignment.setContractor(contractorNagpur);
        assignment.setStatus(AssignmentStatus.SENT);
        assignment.setExpiresAt(LocalDateTime.now().plusDays(2));
        assignment.setCreatedAt(LocalDateTime.now());
        assignment = assignmentRepo.save(assignment);

        mockMvc.perform(get("/api/admin/leads/" + leadNagpur.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leadNagpur.getId()))
                .andExpect(jsonPath("$.data.customerName").value("Sunil Verma"))
                .andExpect(jsonPath("$.data.distanceKm").value(0.7))
                .andExpect(jsonPath("$.data.distanceText").value("0.7 km away"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin API: GET /api/admin/leads/{id}?contractorId={cid} calculates distance for requested contractor")
    public void testAdminLeadDetailWithSpecificContractor() throws Exception {
        mockMvc.perform(get("/api/admin/leads/" + leadNagpur.getId())
                        .param("contractorId", contractorWardha.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leadNagpur.getId()))
                .andExpect(jsonPath("$.data.distanceKm").value(67.0))
                .andExpect(jsonPath("$.data.distanceText").value("67.0 km away"));
    }

    @Test
    @DisplayName("Contractor API: GET /api/contractor/leads/{assignmentId} returns distanceKm")
    public void testContractorLeadDetailApi() throws Exception {
        LeadAssignment assignment = new LeadAssignment();
        assignment.setLead(leadNagpur);
        assignment.setContractor(contractorNagpur);
        assignment.setStatus(AssignmentStatus.SENT);
        assignment.setExpiresAt(LocalDateTime.now().plusDays(2));
        assignment.setCreatedAt(LocalDateTime.now());
        assignment = assignmentRepo.save(assignment);

        mockMvc.perform(get("/api/contractor/leads/" + assignment.getId())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractorNagpur.getId()).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(assignment.getId()))
                .andExpect(jsonPath("$.data.distanceKm").value(0.7))
                .andExpect(jsonPath("$.data.distanceText").value("0.7 km away"));
    }

    @Test
    @DisplayName("Contractor API: Unassigned / missing coordinates returns null distanceKm (not 0.0 or bogus string)")
    public void testContractorLeadDetailMissingCoordsReturnsNull() throws Exception {
        Lead leadWithoutCoords = new Lead();
        leadWithoutCoords.setCustomerName("No Loc Lead");
        leadWithoutCoords.setMobile("9888999000");
        leadWithoutCoords.setAddress("Civil Lines, Nagpur");
        leadWithoutCoords.setPincode("440001");
        leadWithoutCoords.setDistrict("Nagpur");
        leadWithoutCoords.setState("Maharashtra");
        leadWithoutCoords.setStatus(LeadStatus.PENDING);
        leadWithoutCoords.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        leadWithoutCoords.setLatitude(null);
        leadWithoutCoords.setLongitude(null);
        leadWithoutCoords.setCreatedBy("admin");
        leadWithoutCoords = leadRepo.save(leadWithoutCoords);

        LeadAssignment assignment = new LeadAssignment();
        assignment.setLead(leadWithoutCoords);
        assignment.setContractor(contractorNagpur);
        assignment.setStatus(AssignmentStatus.SENT);
        assignment.setExpiresAt(LocalDateTime.now().plusDays(2));
        assignment.setCreatedAt(LocalDateTime.now());
        assignment = assignmentRepo.save(assignment);

        mockMvc.perform(get("/api/contractor/leads/" + assignment.getId())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractorNagpur.getId()).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(assignment.getId()))
                .andExpect(jsonPath("$.data.distanceKm").doesNotExist());
    }
}
