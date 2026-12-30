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

    /** Structured error code for the mobile app to detect specific states (e.g. PROFILE_REJECTED) */
    private String errorCode;

    /** Alias code field expected by mobile app clients (e.g. NOT_REGISTER, REJECTED, DEACTIVE) */
    private String code;

    /** Account/resource status string for structured error or response handling */
    private String status;

    /** Optional extra detail (e.g. the rejection reason text) */
    private String errorDetail;

    /** Optional summary counts object (used by paginated mobile endpoints like GET /api/contractor/leads) */
    private java.util.Map<String, Object> summary;

    // ✅ SUCCESS
    public static <T> ApiResponse<T> ok(String message, T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> ok(String message, T data, java.util.Map<String, Object> summary) {
        ApiResponse<T> r = ok(message, data);
        r.summary = summary;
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

    /**
     * Error with a structured code so the mobile app can show specific screens.
     * e.g. errorCode = "PROFILE_REJECTED", errorDetail = "Documents incomplete"
     */
    public static <T> ApiResponse<T> errorWithCode(String message, String errorCode, String errorDetail) {
        return errorWithCode(message, errorCode, null, errorDetail);
    }

    public static <T> ApiResponse<T> errorWithCode(String message, String errorCode, String status, String errorDetail) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = message;
        r.errorCode = errorCode;
        r.code = errorCode;
        r.status = status;
        r.errorDetail = errorDetail;
        return r;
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
