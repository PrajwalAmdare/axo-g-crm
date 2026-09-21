package com.axog.crm.dto.response;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String refreshToken;
    private String username;
    private String role;
    private String name;
    private java.util.List<String> stateList;
    private java.util.List<String> districtList;

    public LoginResponse(String token, String refreshToken, String username, String role, String name, java.util.List<String> stateList, java.util.List<String> districtList) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.username = username;
        this.role = role;
        this.name = name;
        this.stateList = stateList;
        this.districtList = districtList;
    }
}
