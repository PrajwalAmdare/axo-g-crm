package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.service.OtpService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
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
public class ContractorRegistrationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OtpService otpService;

    @MockBean
    private WhatsAppService whatsAppService;

    @Test
    public void testSendOtp() throws Exception {
        String mobile = "8888877777";
        mockMvc.perform(post("/api/public/contractor/register/send-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"mobile\": \"" + mobile + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.devOtp").exists());
                
        // Verify WhatsApp OTP was sent
        verify(whatsAppService, times(1)).sendOtp(eq(mobile), anyString());
    }

    @Test
    public void testSelfRegister() throws Exception {
        String mobile = "7777766666";
        
        // 1. Generate OTP for registration
        String otp = otpService.generateOtp("reg_" + mobile);

        // 2. Prepare files
        MockMultipartFile aadhar = new MockMultipartFile("aadharImage", "aadhar.jpg", "image/jpeg", "fake content".getBytes());
        MockMultipartFile electric = new MockMultipartFile("electricBillImage", "bill.jpg", "image/jpeg", "fake content".getBytes());
        MockMultipartFile profile = new MockMultipartFile("profileImage", "profile.jpg", "image/jpeg", "fake content".getBytes());

        // 3. Perform registration
        mockMvc.perform(multipart("/api/public/contractor/register")
                .file(aadhar)
                .file(electric)
                .file(profile)
                .param("mobile", mobile)
                .param("altMobile", "9876543210")
                .param("otp", otp)
                .param("contractorName", "API Test Contractor")
                .param("firmName", "Test Firm")
                .param("pincode", "440001")
                .param("district", "Nagpur")
                .param("state", "Maharashtra")
                .param("workCategories", "Civil,Plumbing")
                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.contractorName").value("API Test Contractor"))
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"));
    }

    @Test
    public void testSelfRegister_InvalidOtp() throws Exception {
        String mobile = "6666655555";
        
        mockMvc.perform(multipart("/api/public/contractor/register")
                .param("mobile", mobile)
                .param("otp", "000000") // Wrong OTP
                .param("contractorName", "Invalid OTP Test")
                .param("pincode", "440001")
                .param("district", "Nagpur")
                .param("state", "Maharashtra")
                .param("workCategories", "Civil")
                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isUnauthorized());
    }
}
