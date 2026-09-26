package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.service.OtpService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.axog.crm.service.WhatsAppService;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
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
}
