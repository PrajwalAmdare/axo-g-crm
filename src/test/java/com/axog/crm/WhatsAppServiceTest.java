package com.axog.crm;

import com.axog.crm.service.SettingsService;
import com.axog.crm.service.WhatsAppService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class WhatsAppServiceTest {

    private SettingsService settingsService;
    private WhatsAppService whatsAppService;

    @BeforeEach
    void setUp() {
        settingsService = Mockito.mock(SettingsService.class);
        whatsAppService = new WhatsAppService(settingsService);
    }

    @SuppressWarnings("unchecked")
    @Test
    void testBuildMessageForOtp() throws Exception {
        when(settingsService.getConfig(Mockito.eq("whatsapp_company_id"), Mockito.any())).thenReturn("1035");
        when(settingsService.getConfig(Mockito.eq("whatsapp_tpl_language"), Mockito.any())).thenReturn("en_US");
        when(settingsService.getConfig(Mockito.eq("whatsapp_api_key"), Mockito.any())).thenReturn("test_token");

        // Use reflection to access the private buildMessage method
        Method buildMessageMethod = WhatsAppService.class.getDeclaredMethod("buildMessage", 
                String.class, String.class, List.class, List.class);
        buildMessageMethod.setAccessible(true);

        String mobile = "+91 98068 51570";
        String templateName = "otp";
        List<String> bodyParams = Collections.singletonList("21");
        List<String> buttonParams = Collections.singletonList("23");

        Map<String, Object> payload = (Map<String, Object>) buildMessageMethod.invoke(
                whatsAppService, mobile, templateName, bodyParams, buttonParams);

        // Assertions
        assertEquals("test_token", payload.get("token"));
        assertEquals(1035, payload.get("company_id"));
        assertEquals("919806851570", payload.get("phone"));
        assertEquals("otp", payload.get("template_name"));
        assertEquals("en_US", payload.get("template_language"));

        List<Map<String, Object>> components = (List<Map<String, Object>>) payload.get("components");
        assertNotNull(components);
        assertEquals(2, components.size());

        // Body component
        Map<String, Object> bodyComp = components.get(0);
        assertEquals("body", bodyComp.get("type"));
        List<Map<String, Object>> bodyParamsList = (List<Map<String, Object>>) bodyComp.get("parameters");
        assertEquals(1, bodyParamsList.size());
        assertEquals("text", bodyParamsList.get(0).get("type"));
        assertEquals("21", bodyParamsList.get(0).get("text"));

        // Button component
        Map<String, Object> buttonComp = components.get(1);
        assertEquals("button", buttonComp.get("type"));
        assertEquals("url", buttonComp.get("sub_type"));
        assertEquals("0", buttonComp.get("index"));
        List<Map<String, Object>> buttonParamsList = (List<Map<String, Object>>) buttonComp.get("parameters");
        assertEquals(1, buttonParamsList.size());
        assertEquals("text", buttonParamsList.get(0).get("type"));
        assertEquals("23", buttonParamsList.get(0).get("text"));
    }

    @Test
    void testFormatPhoneNumber() throws Exception {
        Method formatPhoneNumberMethod = WhatsAppService.class.getDeclaredMethod("formatPhoneNumber", String.class);
        formatPhoneNumberMethod.setAccessible(true);

        assertEquals("919806851570", formatPhoneNumberMethod.invoke(whatsAppService, "+91 98068-51570"));
        assertEquals("919806851570", formatPhoneNumberMethod.invoke(whatsAppService, "9806851570"));
        assertEquals("919806851570", formatPhoneNumberMethod.invoke(whatsAppService, "09806851570"));
        assertEquals("", formatPhoneNumberMethod.invoke(whatsAppService, (String) null));
    }
}
