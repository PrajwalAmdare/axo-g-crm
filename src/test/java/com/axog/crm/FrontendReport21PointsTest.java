package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.entity.StateDistrict;
import com.axog.crm.enums.*;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.StateDistrictRepository;
import com.axog.crm.scheduler.LeadExpiryScheduler;
import com.axog.crm.security.JwtTokenProvider;
import com.axog.crm.service.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.otp.expose-dev=true")
@AutoConfigureMockMvc
@Transactional
public class FrontendReport21PointsTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ContractorRepository contractorRepo;
    @Autowired private LeadRepository leadRepo;
    @Autowired private LeadAssignmentRepository assignRepo;
    @Autowired private StateDistrictRepository stateDistrictRepo;
    @Autowired private LocationService locationService;
    @Autowired private OtpService otpService;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private LeadExpiryScheduler leadExpiryScheduler;
    @Autowired private SettingsService settingsService;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @MockBean private WhatsAppService whatsAppService;
    @MockBean private PushNotificationService pushService;

    @PersistenceContext
    private EntityManager em;

    @BeforeEach
    public void stubExternalNotifications() {
        when(whatsAppService.sendOtp(anyString(), anyString())).thenReturn(true);
    }

    private Contractor createPaidActiveContractor(String name, String mobile, String district) {
        Contractor c = new Contractor();
        c.setContractorName(name);
        c.setFirmName(name + " Firm");
        c.setMobile(mobile);
        c.setAltMobile("8" + mobile.substring(1));
        c.setPincode("411001");
        c.setDistrict(district);
        c.setState("Maharashtra");
        c.setWorkCategories("Civil");
        c.setStatus(ContractorStatus.ACTIVE);
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setLatitude(BigDecimal.valueOf(18.5204));
        c.setLongitude(BigDecimal.valueOf(73.8567));
        c.setGrade(3);
        c.setIsLazy(false);
        c.setWarningLevel(0);
        c.setLeadsOnHold(false);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createLead(String name, String mobile, String district, BigDecimal lat, BigDecimal lng) {
        Lead l = new Lead();
        l.setCustomerName(name);
        l.setMobile(mobile);
        l.setAddress("Main Road, " + district);
        l.setPincode("411001");
        l.setDistrict(district);
        l.setState("Maharashtra");
        l.setConstructionWork("Civil");
        l.setStatus(LeadStatus.HOT);
        l.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        l.setLatitude(lat);
        l.setLongitude(lng);
        l.setCreatedBy("superadmin");
        return leadRepo.saveAndFlush(l);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#1 Lazy Profile keeps status ACTIVE, syncs lazyProfile, sorts Lazy below Normal in CRM")
    public void testLazyProfileStatusAndBottomSort() throws Exception {
        Contractor normal = createPaidActiveContractor("AAA_Normal_7001", "9700000001", "Nagpur");
        normal.setCreatedAt(LocalDateTime.now().minusDays(5));
        normal = contractorRepo.saveAndFlush(normal);

        Contractor lazyC = createPaidActiveContractor("ZZZ_Lazy_7002", "9700000002", "Nagpur");
        lazyC.setCreatedAt(LocalDateTime.now()); // newer than normal!
        lazyC = contractorRepo.saveAndFlush(lazyC);

        mockMvc.perform(put("/api/admin/contractors/" + lazyC.getId() + "/lazy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isLazy\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.isLazy").value(true))
                .andExpect(jsonPath("$.data.lazyProfile").value(true));

        em.flush();
        em.clear();

        // App /profile stays ACTIVE with lazyProfile=true
        mockMvc.perform(get("/api/contractor/profile")
                        .with(user("contractor_" + lazyC.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.isLazy").value(true))
                .andExpect(jsonPath("$.data.lazyProfile").value(true));

        // CRM ACTIVE list puts Normal before Lazy even though Lazy is newer
        MvcResult res = mockMvc.perform(get("/api/admin/contractors")
                        .param("status", "ACTIVE")
                        .param("search", "700"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode content = objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("content");
        assertTrue(content.size() >= 2);
        assertEquals(normal.getId().longValue(), content.get(0).path("id").asLong());
        assertEquals(lazyC.getId().longValue(), content.get(content.size() - 1).path("id").asLong());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#2 & #6 Warning Level 0..3 and Grade C+++ sync across CRM and App Profile")
    public void testWarningLevelAndLetterGradeSync() throws Exception {
        Contractor c = createPaidActiveContractor("GradeWarn Contractor", "9700000003", "Pune");

        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\":2,\"reason\":\"Delayed follow-up\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.warningLevel").value(2));

        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/grade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\":4,\"gradeLabel\":\"C+++\",\"reason\":\"Updated tier\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(4))
                .andExpect(jsonPath("$.data.gradeLabel").value("C+++"))
                .andExpect(jsonPath("$.data.displayGrade").value("C+++"));

        // App /profile returns string grade "C+++", numeric gradeStars 4, warningLevel 2, warningStatus
        mockMvc.perform(get("/api/contractor/profile")
                        .with(user("contractor_" + c.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value("C+++"))
                .andExpect(jsonPath("$.data.gradeStars").value(4))
                .andExpect(jsonPath("$.data.gradeLabel").value("C+++"))
                .andExpect(jsonPath("$.data.warningLevel").value(2))
                .andExpect(jsonPath("$.data.warningStatus").value("Warning 2"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#3 App /profile/edit-request preserves GPS lat/lng and Admin approve records ProfileHistory")
    public void testProfileEditRequestFullFieldsAndHistory() throws Exception {
        Contractor c = createPaidActiveContractor("EditReq Contractor", "9700000004", "Pune");
        String principal = "contractor_" + c.getId();

        Map<String, Object> req = new LinkedHashMap<>();
        req.put("firmName", "Updated Infra LLP");
        req.put("mobile", "9700000094");
        req.put("pincode", "411057");
        req.put("district", "Pune");
        req.put("state", "Maharashtra");
        req.put("servicePincodes", "411057,411045");
        req.put("serviceDistricts", "Pune,Satara");
        req.put("latitude", 18.591234);
        req.put("longitude", 73.738912);

        MvcResult postRes = mockMvc.perform(post("/api/contractor/profile/edit-request")
                        .with(user(principal).roles("CONTRACTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();
        long reqId = objectMapper.readTree(postRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // pendingEditRequest (boolean) and pendingEdit object exposed on GET /api/contractor/profile
        mockMvc.perform(get("/api/contractor/profile").with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingEditRequest").value(true))
                .andExpect(jsonPath("$.data.pendingEdit.id").value(reqId))
                .andExpect(jsonPath("$.data.pendingEdit.status").value("PENDING"));

        // Admin approves edit request
        mockMvc.perform(post("/api/admin/profile-edits/" + reqId + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        em.flush();
        em.clear();

        Contractor updated = contractorRepo.findById(c.getId()).orElseThrow(AssertionError::new);
        assertEquals("Updated Infra LLP", updated.getFirmName());
        assertEquals("9700000094", updated.getMobile());
        assertEquals("411057", updated.getPincode());
        assertEquals("Pune,Satara", updated.getServiceDistricts());
        assertEquals(0, BigDecimal.valueOf(18.591234).compareTo(updated.getLatitude()));
        assertEquals(0, BigDecimal.valueOf(73.738912).compareTo(updated.getLongitude()));

        mockMvc.perform(get("/api/admin/profile-edits/history/" + c.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#4 Out-of-radius flagging + strict enforcement bypassable only via allowOutOfRadius=true")
    public void testMatchingRadiusFlagAndEnforcement() throws Exception {
        // Use an isolated district so existing live-DB contractors don't push farC past .limit(limit)
        Contractor nearC = createPaidActiveContractor("Near Iso C", "9700000005", "RadiusIsoDist");
        Contractor farC = createPaidActiveContractor("Far Iso C", "9700000006", "RadiusIsoDist");
        farC.setLatitude(BigDecimal.valueOf(19.9975));
        farC.setLongitude(BigDecimal.valueOf(73.7898));
        contractorRepo.saveAndFlush(farC);

        Lead lead = createLead("Radius Test Lead", "9711000001", "RadiusIsoDist",
                BigDecimal.valueOf(18.5204), BigDecimal.valueOf(73.8567));

        Map<String, String> cfg = new HashMap<>();
        cfg.put("matching_radius_km", "50");
        cfg.put("enforce_matching_radius", "true");
        settingsService.updateConfigs(cfg);

        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/contractors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id==" + nearC.getId() + ")].outOfRadius", hasItem(false)))
                .andExpect(jsonPath("$.data[?(@.id==" + farC.getId() + ")].outOfRadius", hasItem(true)));

        // Strictly enforced -> assign without allowOutOfRadius throws 400
        mockMvc.perform(post("/api/admin/leads/" + lead.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contractorIds\":[" + farC.getId() + "]}"))
                .andExpect(status().isBadRequest());

        // With allowOutOfRadius=true succeeds
        mockMvc.perform(post("/api/admin/leads/" + lead.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contractorIds\":[" + farC.getId() + "],\"allowOutOfRadius\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].outOfRadius").value(true));
    }

    @Test
    @DisplayName("#5 LocationService deduplicates normalized 'Pune District' variants into a single 'Pune' entry")
    public void testLocationDistrictDeduplication() {
        long testStateId = 99991L;
        StateDistrict d1 = new StateDistrict();
        d1.setId(999901L);
        d1.setStateId(testStateId);
        d1.setStateName("TestState");
        d1.setDistrictName("Pune");
        StateDistrict d2 = new StateDistrict();
        d2.setId(999902L);
        d2.setStateId(testStateId);
        d2.setStateName("TestState");
        d2.setDistrictName("Pune District");
        stateDistrictRepo.saveAll(Arrays.asList(d1, d2));
        em.flush();

        List<StateDistrict> list = locationService.getDistrictsByState(testStateId);
        long puneCount = list.stream()
                .filter(d -> "Pune".equalsIgnoreCase(d.getDistrictName()))
                .count();
        assertEquals(1, puneCount);
    }

    @Test
    @DisplayName("#7 300s OTP expiry, 90d Contractor JWT expiry, and 403 (never 401) for Unpaid leads")
    public void testOtpTtlJwt90DaysAndForbiddenNot401() throws Exception {
        assertEquals(300, otpService.getOtpTtlSeconds());

        Contractor unpaid = createPaidActiveContractor("Unpaid 90d JWT", "9700000007", "Nagpur");
        unpaid.setPackagePlan(null);
        unpaid.setSubscriptionStart(null);
        unpaid.setSubscriptionExpiry(null);
        unpaid = contractorRepo.saveAndFlush(unpaid);

        String otp = otpService.generateOtp(unpaid.getMobile());
        MvcResult loginRes = mockMvc.perform(post("/api/auth/contractor/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + unpaid.getMobile() + "\",\"otp\":\"" + otp + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isPaid").value(false))
                .andExpect(jsonPath("$.data.subscriptionActive").value(false))
                .andReturn();

        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString())
                .path("data").path("token").asText();
        assertTrue(jwtTokenProvider.validateToken(token));
        Claims claims = Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token).getBody();
        long ttlDays = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / (1000L * 60 * 60 * 24);
        assertTrue(ttlDays >= 89, "Expected contractor JWT TTL >= 89 days, got " + ttlDays);

        // Using real JWT Bearer token: unpaid contractor MUST get 403 (not 401) on /leads
        mockMvc.perform(get("/api/contractor/leads")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("#8 Inquiry OTP scope isolation, +91 login normalization, and mobile==altMobile validation")
    public void testOtpScopeIsolationAndPhoneNormalization() throws Exception {
        Contractor c = createPaidActiveContractor("Normalized Phone C", "9700000008", "Pune");

        // Verify inquiry OTP does NOT allow contractor verify-otp without requesting contractor login OTP
        String inqOtp = otpService.generateOtp("inq_" + c.getMobile());
        assertTrue(otpService.verifyOtp("inq_" + c.getMobile(), inqOtp));
        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"+91 " + c.getMobile() + "\",\"otp\":\"" + inqOtp + "\"}"))
                .andExpect(status().isUnauthorized());

        // Sending & verifying OTP with +91 prefix finds 10-digit DB contractor
        MvcResult sendRes = mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"+91 " + c.getMobile() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.otpTtlSeconds").value(300))
                .andReturn();
        String devOtp = objectMapper.readTree(sendRes.getResponse().getContentAsString())
                .path("data").path("devOtp").asText();
        // WhatsApp OTP is routed to contractor's altMobile ("8700000008") even when login input uses +91 mobile
        verify(whatsAppService, atLeastOnce()).sendOtp(eq(c.getAltMobile()), anyString());

        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"+91" + c.getMobile() + "\",\"otp\":\"" + devOtp + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contractorId").value(c.getId()));

        // Different mobile & altMobile works end-to-end: /register/send-otp routes OTP to altMobile (WhatsApp),
        // and /register verifies OTP consistently even though mobile != altMobile
        String regMobile = "9700000088";
        String regAltMobile = "8700000088";
        MvcResult regOtpRes = mockMvc.perform(post("/api/public/contractor/register/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"+91 " + regMobile + "\",\"altMobile\":\"+91 " + regAltMobile + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        verify(whatsAppService, atLeastOnce()).sendOtp(eq(regAltMobile), anyString());
        String regOtp = objectMapper.readTree(regOtpRes.getResponse().getContentAsString())
                .path("data").path("devOtp").asText();

        MockMultipartFile aadhar = new MockMultipartFile("aadharImage", "a.jpg", "image/jpeg", "1".getBytes());
        MockMultipartFile electric = new MockMultipartFile("electricBillImage", "b.jpg", "image/jpeg", "1".getBytes());
        mockMvc.perform(multipart("/api/public/contractor/register")
                        .file(aadhar).file(electric)
                        .param("mobile", "+91 " + regMobile)
                        .param("altMobile", regAltMobile)
                        .param("otp", regOtp)
                        .param("contractorName", "Diff Num Reg")
                        .param("pincode", "411001")
                        .param("district", "Pune")
                        .param("state", "Maharashtra")
                        .param("workCategories", "Civil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contractorName").value("Diff Num Reg"))
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"));

        Contractor savedDiff = contractorRepo.findAllByMobile(regMobile).stream().findFirst().orElseThrow(AssertionError::new);
        assertEquals(regMobile, savedDiff.getMobile());
        assertEquals(regAltMobile, savedDiff.getAltMobile());

        // Same mobile & +91 altMobile ALSO works seamlessly (normalized to 10 digits)
        String sameNum = "9700000089";
        String sameOtp = otpService.generateOtp("reg_" + sameNum);
        mockMvc.perform(multipart("/api/public/contractor/register")
                        .file(aadhar).file(electric)
                        .param("mobile", sameNum)
                        .param("altMobile", "+91 " + sameNum)
                        .param("otp", sameOtp)
                        .param("contractorName", "Same Num Reg")
                        .param("pincode", "411001")
                        .param("district", "Pune")
                        .param("state", "Maharashtra")
                        .param("workCategories", "Civil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contractorName").value("Same Num Reg"))
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"));

        Contractor savedSame = contractorRepo.findAllByMobile(sameNum).stream().findFirst().orElseThrow(AssertionError::new);
        assertEquals(sameNum, savedSame.getMobile());
        assertEquals(sameNum, savedSame.getAltMobile());
    }

    @Test
    @DisplayName("#9 & #10 Unregistered, Rejected, Deactivated & Expired accounts return 403 JSON with errorCode")
    public void testLoginAccountStatusErrorCodesReturn403Json() throws Exception {
        // Unregistered -> 403 NOT_REGISTER
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9988770099\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("NOT_REGISTER"));

        // Rejected registration -> 403 PROFILE_REJECTED / status REJECTED
        Contractor rej = createPaidActiveContractor("Rej C", "9700000009", "Pune");
        rej.setStatus(ContractorStatus.DEACTIVATED);
        rej.setRegistrationStatus(RegistrationStatus.REJECTED);
        rej.setRejectionReason("Docs blurred");
        contractorRepo.saveAndFlush(rej);
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + rej.getMobile() + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("PROFILE_REJECTED"))
                .andExpect(jsonPath("$.status").value("REJECTED"));

        // Deactivated -> 403 DEACTIVE / status DEACTIVE
        Contractor deact = createPaidActiveContractor("Deact C", "9700000099", "Pune");
        deact.setStatus(ContractorStatus.DEACTIVATED);
        contractorRepo.saveAndFlush(deact);
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + deact.getMobile() + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("DEACTIVE"))
                .andExpect(jsonPath("$.status").value("DEACTIVE"));

        // Banned (BLOCKED) -> 403 ACCOUNT_BLOCKED / status BLOCKED
        Contractor blk = createPaidActiveContractor("Blk C", "9700000010", "Pune");
        blk.setStatus(ContractorStatus.BLOCKED);
        contractorRepo.saveAndFlush(blk);
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + blk.getMobile() + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCOUNT_BLOCKED"))
                .andExpect(jsonPath("$.status").value("BLOCKED"));

        // Subscription Expired -> 403 PACKAGE_EXPIRED
        Contractor exp = createPaidActiveContractor("Exp C", "9700000011", "Pune");
        exp.setSubscriptionExpiry(LocalDate.now().minusDays(2));
        contractorRepo.saveAndFlush(exp);
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + exp.getMobile() + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("PACKAGE_EXPIRED"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#11, #13 & #14 District Broadcast + Unpaid Approval + UNPAID CRM Tab + Leads Hold + Unpaid Campaign")
    public void testDistrictAndUnpaidBroadcastAndUnpaidFlow() throws Exception {
        Contractor pendingUnpaid = createPaidActiveContractor("Unpaid Flow C", "9700000012", "Pune District");
        pendingUnpaid.setStatus(ContractorStatus.PENDING_APPROVAL);
        pendingUnpaid.setPackagePlan(null);
        pendingUnpaid.setSubscriptionStart(null);
        pendingUnpaid.setSubscriptionExpiry(null);
        pendingUnpaid = contractorRepo.saveAndFlush(pendingUnpaid);

        // Approve WITHOUT package succeeds -> status ACTIVE, isPaid false
        mockMvc.perform(put("/api/admin/contractors/" + pendingUnpaid.getId() + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.isPaid").value(false));

        // Stats and UNPAID filter include this contractor
        mockMvc.perform(get("/api/admin/contractors/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unpaid").value(greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/admin/contractors")
                        .param("status", "UNPAID")
                        .param("search", "9700000012"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].id").value(pendingUnpaid.getId()));

        Contractor paidMumbai = createPaidActiveContractor("Paid Mumbai C", "9700000013", "Mumbai");

        // District-scoped campaign for Pune (normalized against "Pune District")
        mockMvc.perform(post("/api/admin/contractors/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pune Offer\",\"description\":\"Only Pune\",\"targetScope\":\"DISTRICTS\",\"targetDistricts\":\"Pune\",\"audienceType\":\"ALL\"}"))
                .andExpect(status().isOk());

        // UNPAID-only campaign
        mockMvc.perform(post("/api/admin/contractors/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pay Now\",\"description\":\"Renew pack\",\"targetScope\":\"ALL\",\"audienceType\":\"UNPAID\"}"))
                .andExpect(status().isOk());

        // Unpaid Pune contractor sees both notes; Paid Mumbai sees neither
        mockMvc.perform(get("/api/contractor/notes")
                        .with(user("contractor_" + pendingUnpaid.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", hasItems("Pune Offer", "Pay Now")));

        mockMvc.perform(get("/api/contractor/notes")
                        .with(user("contractor_" + paidMumbai.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Pune Offer"))))
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Pay Now"))));

        // Paid contractor works on leads until Admin puts leadsOnHold=true -> 403
        mockMvc.perform(get("/api/contractor/leads")
                        .with(user("contractor_" + paidMumbai.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/admin/contractors/" + paidMumbai.getId() + "/leads-hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"leadsOnHold\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.leadsOnHold").value(true));

        mockMvc.perform(get("/api/contractor/leads")
                        .with(user("contractor_" + paidMumbai.getId()).roles("CONTRACTOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("#12, #15, #17 & #18 48h Expiry + Unopened Open Counter + Admin-Only Site Final + 3 Finals Free 5yr")
    public void testExpiryOpenCounterAndAdminOnlySiteFinal() throws Exception {
        Contractor c = createPaidActiveContractor("SiteFinal & Expiry C", "9700000014", "Nagpur");
        String principal = "contractor_" + c.getId();

        Lead l1 = createLead("Lead One", "9711000011", "Nagpur", BigDecimal.valueOf(21.14), BigDecimal.valueOf(79.08));
        Lead l2 = createLead("Lead Two", "9711000012", "Nagpur", BigDecimal.valueOf(21.14), BigDecimal.valueOf(79.08));
        Lead l3 = createLead("Lead Three", "9711000013", "Nagpur", BigDecimal.valueOf(21.14), BigDecimal.valueOf(79.08));
        Lead lExp = createLead("Lead Expired", "9711000014", "Nagpur", BigDecimal.valueOf(21.14), BigDecimal.valueOf(79.08));

        LeadAssignment a1 = new LeadAssignment();
        a1.setLead(l1); a1.setContractor(c); a1.setStatus(AssignmentStatus.SEND);
        a1.setIsViewed(false); a1.setPhoneRevealed(false); a1.setExpiresAt(LocalDateTime.now().plusHours(48));
        a1 = assignRepo.saveAndFlush(a1);

        LeadAssignment a2 = new LeadAssignment();
        a2.setLead(l2); a2.setContractor(c); a2.setStatus(AssignmentStatus.ACCEPTED);
        a2.setIsViewed(true); a2.setPhoneRevealed(true); a2.setExpiresAt(LocalDateTime.now().plusHours(48));
        a2 = assignRepo.saveAndFlush(a2);

        LeadAssignment a3 = new LeadAssignment();
        a3.setLead(l3); a3.setContractor(c); a3.setStatus(AssignmentStatus.ACCEPTED);
        a3.setIsViewed(true); a3.setPhoneRevealed(true); a3.setExpiresAt(LocalDateTime.now().plusHours(48));
        a3 = assignRepo.saveAndFlush(a3);

        LeadAssignment aExp = new LeadAssignment();
        aExp.setLead(lExp); aExp.setContractor(c); aExp.setStatus(AssignmentStatus.SEND);
        aExp.setIsViewed(false); aExp.setPhoneRevealed(false); aExp.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        aExp = assignRepo.saveAndFlush(aExp);

        // Run scheduler -> aExp becomes EXPIRED and notifies contractor
        leadExpiryScheduler.expireStaleAssignments();
        em.flush();
        em.clear();
        verify(pushService, times(1)).notifyLeadExpired(org.mockito.ArgumentMatchers.any(LeadAssignment.class));

        // Expired assignment cannot be accepted
        mockMvc.perform(post("/api/contractor/leads/" + aExp.getId() + "/accept")
                        .with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isBadRequest());

        // GET /leads shows unopenedPending == 1, expired == 1, and EXPIRED list includes aExp
        mockMvc.perform(get("/api/contractor/leads").with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.active").value(3))
                .andExpect(jsonPath("$.summary.pending").value(1))
                .andExpect(jsonPath("$.summary.accepted").value(2))
                .andExpect(jsonPath("$.summary.expired").value(1))
                .andExpect(jsonPath("$.summary.unopenedPending").value(1));

        // Point #17: Contractor opens a1 -> unopenedPending drops to 0!
        mockMvc.perform(post("/api/contractor/leads/" + a1.getId() + "/open")
                        .with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isViewed").value(true));

        mockMvc.perform(get("/api/contractor/leads").with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.unopenedPending").value(0));

        // Point #18: App trying SITE_FINAL -> 403 Forbidden
        mockMvc.perform(post("/api/contractor/leads/" + a2.getId() + "/action")
                        .with(user(principal).roles("CONTRACTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"SITE_FINAL\"}"))
                .andExpect(status().isForbidden());

        // Admin marks 3 leads Site Final -> 3rd one auto-grants FREE_5YEAR!
        mockMvc.perform(put("/api/admin/contractors/assignments/" + a1.getId() + "/site-final")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"siteFinal\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.siteFinal").value(true))
                .andExpect(jsonPath("$.data.contractorAction").value("SITE_FINAL"));

        mockMvc.perform(put("/api/admin/contractors/assignments/" + a2.getId() + "/site-final")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"siteFinal\":true}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/admin/contractors/assignments/" + a3.getId() + "/site-final")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"siteFinal\":true}"))
                .andExpect(status().isOk());

        em.flush();
        em.clear();

        Contractor after3 = contractorRepo.findById(c.getId()).orElseThrow(AssertionError::new);
        assertEquals(PackagePlan.FREE_5YEAR, after3.getPackagePlan());

        mockMvc.perform(get("/api/contractor/profile").with(user(principal).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.siteFinalCount").value(3))
                .andExpect(jsonPath("$.data.totalFinals").value(3))
                .andExpect(jsonPath("$.data.packagePlan").value("FREE_5YEAR"));
    }
}
