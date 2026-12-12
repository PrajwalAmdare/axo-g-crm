package com.axog.crm.exception;

import com.axog.crm.dto.response.ExcelExportRequestResponse;

/**
 * Thrown when a user attempts to download an Excel export before its
 * mandatory 30-minute security delay has elapsed.
 */
public class ExportLockedException extends RuntimeException {

    private final ExcelExportRequestResponse requestData;

    public ExportLockedException(String message, ExcelExportRequestResponse requestData) {
        super(message);
        this.requestData = requestData;
    }

    public ExcelExportRequestResponse getRequestData() {
        return requestData;
    }
}
