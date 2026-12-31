package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.entity.Contractor;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.service.OtpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.axog.crm.service.WhatsAppService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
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

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private ObjectMapper objectMapper;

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

    @Test
    public void testSelfRegister_SanitizesFilenameAndEvictsOtpAliases() throws Exception {
        String mobile = "6555544444";
        String altMobile = "6444433333";

        when(whatsAppService.sendOtp(anyString(), anyString())).thenReturn(true);

        MvcResult sendRes = mockMvc.perform(post("/api/public/contractor/register/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\": \"" + mobile + "\", \"altMobile\": \"" + altMobile + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String otp = objectMapper.readTree(sendRes.getResponse().getContentAsString())
                .path("data").path("devOtp").asText();

        MockMultipartFile unsafeProfile = new MockMultipartFile(
                "profileImage", "../bad name (1).jpg", "image/jpeg", "img".getBytes());

        mockMvc.perform(multipart("/api/public/contractor/register")
                        .file(unsafeProfile)
                        .param("mobile", mobile)
                        .param("altMobile", altMobile)
                        .param("otp", otp)
                        .param("contractorName", "Sanitize Test Contractor")
                        .param("pincode", "440001")
                        .param("district", "Nagpur")
                        .param("state", "Maharashtra")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk());

        List<Contractor> saved = contractorRepo.findAllByMobile(mobile);
        assertFalse(saved.isEmpty());
        String savedImg = saved.get(0).getProfileImage();
        assertNotNull(savedImg);
        assertFalse(savedImg.contains(".."));
        assertFalse(savedImg.contains("/"));
        assertFalse(savedImg.contains(" "));

        // Replay using altMobile must fail after registration completes
        mockMvc.perform(post("/api/public/contractor/register/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\": \"" + altMobile + "\", \"otp\": \"" + otp + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
