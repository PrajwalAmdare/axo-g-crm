package com.axog.crm.util;

import com.axog.crm.dto.response.ContractorResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates formatted .xlsx workbooks for filtered contractor exports.
 */
public final class ContractorExcelExporter {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] HEADERS = {
            "ID", "Registered Date", "Contractor Name", "Firm Name",
            "Mobile", "Alt Mobile", "Email",
            "District", "Service Districts", "State", "Pincode", "Area",
            "Work Categories", "Working Pattern", "Experience (Yrs)", "Grade",
            "Status", "Subscription", "Package Plan", "Package Amount",
            "Sub Start", "Sub Expiry",
            "Assigned Leads", "Accepted Leads", "Interested Leads",
            "Hot Leads", "Warm Leads", "Cold Leads", "Site Finals",
            "Reason / Notes"
    };

    private static final int[] COL_WIDTHS = {
            2400, 4800, 6200, 6200,
            3800, 3800, 6000,
            4200, 5600, 4200, 2800, 4800,
            6000, 5200, 3600, 2400,
            5000, 3400, 4200, 3800,
            3400, 3400,
            3600, 3600, 3800,
            3000, 3000, 3000, 3000,
            6400
    };

    private ContractorExcelExporter() {
    }

    public static byte[] export(List<ContractorResponse> contractors) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Contractors");
            sheet.createFreezePane(0, 1);

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(24);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, COL_WIDTHS[i]);
            }

            int rowIdx = 1;
            if (contractors != null) {
                for (ContractorResponse c : contractors) {
                    Row row = sheet.createRow(rowIdx++);
                    writeContractorRow(row, c);
                }
            }

            int lastRow = Math.max(0, rowIdx - 1);
            sheet.setAutoFilter(new CellRangeAddress(0, lastRow, 0, HEADERS.length - 1));

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate contractor Excel export", e);
        }
    }

    private static void writeContractorRow(Row row, ContractorResponse c) {
        int col = 0;
        setLongCell(row, col++, c.getId());
        setStrCell(row, col++, fmtDateTime(c.getCreatedAt()));
        setStrCell(row, col++, c.getContractorName());
        setStrCell(row, col++, c.getFirmName());
        setStrCell(row, col++, c.getMobile());
        setStrCell(row, col++, c.getAltMobile());
        setStrCell(row, col++, c.getEmail());
        setStrCell(row, col++, c.getDistrict());
        setStrCell(row, col++, c.getServiceDistricts());
        setStrCell(row, col++, c.getState());
        setStrCell(row, col++, c.getPincode());
        setStrCell(row, col++, c.getArea());
        setStrCell(row, col++, c.getWorkCategories());
        setStrCell(row, col++, c.getWorkingPattern());
        setNumCell(row, col++, c.getExperienceYears());
        setNumCell(row, col++, c.getGrade());
        setStrCell(row, col++, c.getStatus() != null ? c.getStatus().name() : "");
        setStrCell(row, col++, c.isSubscriptionActive() ? "Active" : "Expired");
        setStrCell(row, col++, c.getPackageName() != null && !c.getPackageName().trim().isEmpty()
                ? c.getPackageName()
                : (c.getPackagePlan() != null ? c.getPackagePlan().name() : ""));
        setNumCell(row, col++, c.getPackageAmount());
        setStrCell(row, col++, fmtDate(c.getSubscriptionStart()));
        setStrCell(row, col++, fmtDate(c.getSubscriptionExpiry()));

        long assigned = c.getAssignedCount() != null ? c.getAssignedCount()
                : (c.getTotalLeadsSent() != null ? c.getTotalLeadsSent().longValue() : 0L);
        long accepted = c.getAcceptedCount() != null ? c.getAcceptedCount()
                : (c.getTotalLeadsAccepted() != null ? c.getTotalLeadsAccepted().longValue() : 0L);
        long interested = c.getTotalInterestedLeads() != null ? c.getTotalInterestedLeads().longValue() : 0L;
        long hot = c.getHotLeadsCount() != null ? c.getHotLeadsCount()
                : (c.getHotLeadsSent() != null ? c.getHotLeadsSent().longValue() : 0L);
        long warm = c.getWarmLeadsCount() != null ? c.getWarmLeadsCount()
                : (c.getWarmLeadsSent() != null ? c.getWarmLeadsSent().longValue() : 0L);
        long cold = c.getColdLeadsCount() != null ? c.getColdLeadsCount()
                : (c.getColdLeadsSent() != null ? c.getColdLeadsSent().longValue() : 0L);
        long finals = c.getTotalFinals() != null ? c.getTotalFinals().longValue() : 0L;

        setLongCell(row, col++, assigned);
        setLongCell(row, col++, accepted);
        setLongCell(row, col++, interested);
        setLongCell(row, col++, hot);
        setLongCell(row, col++, warm);
        setLongCell(row, col++, cold);
        setLongCell(row, col++, finals);

        String reason = c.getBlockReason() != null && !c.getBlockReason().trim().isEmpty()
                ? c.getBlockReason()
                : c.getRejectionReason();
        setStrCell(row, col, reason);
    }

    private static void setStrCell(Row row, int idx, String value) {
        row.createCell(idx).setCellValue(value != null ? value : "");
    }

    private static void setNumCell(Row row, int idx, Integer value) {
        if (value != null) {
            row.createCell(idx).setCellValue(value);
        } else {
            row.createCell(idx).setCellValue("");
        }
    }

    private static void setLongCell(Row row, int idx, Long value) {
        if (value != null) {
            row.createCell(idx).setCellValue(value);
        } else {
            row.createCell(idx).setCellValue(0);
        }
    }

    private static String fmtDateTime(LocalDateTime dt) {
        return dt != null ? DATE_TIME_FMT.format(dt) : "";
    }

    private static String fmtDate(LocalDate d) {
        return d != null ? DATE_FMT.format(d) : "";
    }
}
