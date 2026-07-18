package com.axog.crm.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp = LocalDateTime.now();

    // ✅ SUCCESS
    public static <T> ApiResponse<T> ok(String message, T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> ok(String message) {
        return ok(message, null);
    }

    // ❌ ERROR
    public static <T> ApiResponse<T> error(String message, T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> error(String message) {
        return error(message, null);
    }

    // ⚠️ FAIL
    public static <T> ApiResponse<T> fail(String message, T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> fail(String message) {
        return fail(message, null);
    }
}