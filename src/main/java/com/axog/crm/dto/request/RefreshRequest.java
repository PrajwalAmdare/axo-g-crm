package com.axog.crm.dto.request;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
    private String username;
}
