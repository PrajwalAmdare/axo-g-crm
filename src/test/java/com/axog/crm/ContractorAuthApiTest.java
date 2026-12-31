package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.service.OtpService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.axog.crm.service.WhatsAppService;
import java.time.LocalDate;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest(properties = "app.otp.expose-dev=true")
@AutoConfigureMockMvc
@Transactional
public class ContractorAuthApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OtpService otpService;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WhatsAppService whatsAppService;

    @Test
    public void testSendOtp_DummyContractor() throws Exception {
        // The controller handles "9999999999" as a dummy contractor.
        String mobile = "9999999999";
        
        mockMvc.perform(post("/api/auth/contractor/send-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mobile\": \"" + mobile + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.devOtp").exists());
                
        // Verify WhatsApp OTP was sent
        verify(whatsAppService, times(1)).sendOtp(eq(mobile), anyString());
    }

    @Test
    public void testVerifyOtp_DummyContractor() throws Exception {
        String mobile = "9999999999";
        
        // 1. Generate OTP
        String otp = otpService.generateOtp(mobile);

        // 2. Verify OTP
        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mobile\": \"" + mobile + "\", \"otp\": \"" + otp + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.data.contractorId").exists());
    }

    @Test
    public void testVerifyOtp_InvalidOtp() throws Exception {
        String mobile = "9999999999";
        
        // Use a wrong OTP
        String wrongOtp = "000000";

        // Attempt verify
        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mobile\": \"" + mobile + "\", \"otp\": \"" + wrongOtp + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired OTP"));
    }

    @Test
    public void testVerifyOtp_EvictsAltMobileAliasAfterSuccess() throws Exception {
        Contractor c = new Contractor();
        c.setContractorName("Alias Test Contractor");
        c.setFirmName("Alias Firm");
        c.setMobile("9111222333");
        c.setAltMobile("9444555666");
        c.setPincode("440001");
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now());
        c.setSubscriptionExpiry(LocalDate.now().plusDays(90));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        contractorRepo.saveAndFlush(c);

        when(whatsAppService.sendOtp(anyString(), anyString())).thenReturn(true);

        MvcResult sendRes = mockMvc.perform(post("/api/auth/contractor/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\": \"9111222333\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(sendRes.getResponse().getContentAsString());
        String otp = root.path("data").path("devOtp").asText();

        // Primary verify succeeds
        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\": \"9111222333\", \"otp\": \"" + otp + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());

        // Replay using altMobile must fail because all aliases are evicted
        mockMvc.perform(post("/api/auth/contractor/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\": \"9444555666\", \"otp\": \"" + otp + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
