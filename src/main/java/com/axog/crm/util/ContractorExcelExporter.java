package com.axog.crm.util;

import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.enums.ContractorStatus;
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
            "ID", "Registered Date", "Contractor Name", "Firm Name", "Mobile", "Alt Mobile",
            "Email", "State", "District", "Pincode", "Area", "Home Address", "Office Address",
            "Work Categories", "Working Pattern", "Experience (Years)", "Grade",
            "Service Districts", "Service Pincodes", "Subscription Plan", "Package Name",
            "Package Amount", "Discount", "GST (%)", "Subscription Start", "Subscription Expiry",
            "Subscription Active", "Status", "Reason", "Assigned Leads", "Accepted Leads",
            "Hot Leads", "Warm Leads", "Interested Leads", "Cold Leads", "Site Finals",
            "Lazy Profile", "GST Number", "Registered By"
    };

    private static final int[] COL_WIDTHS = {
            2400, 4800, 6200, 6200, 3800, 3800,
            6000, 4200, 4200, 2800, 4800, 6800, 6800,
            6000, 5200, 3800, 2400,
            5600, 5200, 4200, 4800,
            3800, 3000, 2800, 3800, 3800,
            3800, 5000, 6400, 3600, 3600,
            3000, 3000, 3800, 3000, 3000,
            3000, 4600, 4600
    };

    private static final String[] EMAIL_HEADERS = {
            "Sr. No.", "Email ID", "Contractor Name", "Firm Name",
            "Mobile", "State", "District", "Status"
    };

    private static final int[] EMAIL_COL_WIDTHS = {
            2600, 7600, 6200, 6200, 3800, 4200, 4200, 4800
    };

    private ContractorExcelExporter() {
    }

    public static byte[] export(List<ContractorResponse> contractors) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = createStyledSheet(wb, "Contractors", HEADERS, COL_WIDTHS);

            int rowIdx = 1;
            if (contractors != null) {
                for (ContractorResponse r : contractors) {
                    Row row = sheet.createRow(rowIdx++);
                    writeContractorRow(row, r);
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

    /** Generates a dedicated Excel sheet listing contractor email IDs with summary details. */
    public static byte[] exportEmails(List<ContractorResponse> contractors) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = createStyledSheet(wb, "Contractor Emails", EMAIL_HEADERS, EMAIL_COL_WIDTHS);

            int rowIdx = 1;
            if (contractors != null) {
                for (ContractorResponse r : contractors) {
                    Row row = sheet.createRow(rowIdx);
                    Object[] vals = {
                            rowIdx,
                            str(r.getEmail()),
                            str(r.getContractorName()),
                            str(r.getFirmName()),
                            str(r.getMobile()),
                            str(r.getState()),
                            str(r.getDistrict()),
                            r.getStatus() != null ? r.getStatus().name() : ""
                    };
                    writeRowCells(row, vals);
                    rowIdx++;
                }
            }

            int lastRow = Math.max(0, rowIdx - 1);
            sheet.setAutoFilter(new CellRangeAddress(0, lastRow, 0, EMAIL_HEADERS.length - 1));

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate contractor email Excel export", e);
        }
    }

    private static Sheet createStyledSheet(XSSFWorkbook wb, String sheetName, String[] headers, int[] colWidths) {
        Sheet sheet = wb.createSheet(sheetName);
        sheet.createFreezePane(0, 1);

        CellStyle headerStyle = wb.createCellStyle();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(24);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, colWidths[i]);
        }
        return sheet;
    }

    private static void writeContractorRow(Row row, ContractorResponse r) {
        String reason = r.getStatus() == ContractorStatus.BLOCKED
                ? str(r.getBlockReason())
                : str(r.getRejectionReason());
        String pkgName = (r.getPackageName() != null && !r.getPackageName().trim().isEmpty())
                ? r.getPackageName()
                : (r.getPackagePlan() != null ? r.getPackagePlan().name() : "");

        long assigned = r.getAssignedCount() != null ? r.getAssignedCount()
                : (r.getTotalLeadsSent() != null ? r.getTotalLeadsSent().longValue() : 0L);
        long accepted = r.getAcceptedCount() != null ? r.getAcceptedCount()
                : (r.getTotalLeadsAccepted() != null ? r.getTotalLeadsAccepted().longValue() : 0L);
        long interested = r.getTotalInterestedLeads() != null ? r.getTotalInterestedLeads().longValue() : 0L;
        long hot = r.getHotLeadsCount() != null ? r.getHotLeadsCount()
                : (r.getHotLeadsSent() != null ? r.getHotLeadsSent().longValue() : 0L);
        long warm = r.getWarmLeadsCount() != null ? r.getWarmLeadsCount()
                : (r.getWarmLeadsSent() != null ? r.getWarmLeadsSent().longValue() : 0L);
        long cold = r.getColdLeadsCount() != null ? r.getColdLeadsCount()
                : (r.getColdLeadsSent() != null ? r.getColdLeadsSent().longValue() : 0L);
        long finals = r.getTotalFinals() != null ? r.getTotalFinals().longValue() : 0L;

        Object[] vals = {
                r.getId(),
                fmtDateTime(r.getCreatedAt()),
                str(r.getContractorName()),
                str(r.getFirmName()),
                str(r.getMobile()),
                str(r.getAltMobile()),
                str(r.getEmail()),
                str(r.getState()),
                str(r.getDistrict()),
                str(r.getPincode()),
                str(r.getArea()),
                str(r.getHomeAddress()),
                str(r.getOfficeAddress()),
                str(r.getWorkCategories()),
                str(r.getWorkingPattern()),
                r.getExperienceYears() != null ? r.getExperienceYears() : 0,
                r.getGrade() != null ? r.getGrade() : 0,
                str(r.getServiceDistricts()),
                str(r.getServicePincodes()),
                r.getPackagePlan() != null ? r.getPackagePlan().name() : "",
                pkgName,
                r.getPackageAmount() != null ? r.getPackageAmount() : 0,
                r.getPackageDiscount() != null ? r.getPackageDiscount() : 0.0,
                r.getPackageGst() != null ? r.getPackageGst() : 0.0,
                fmtDate(r.getSubscriptionStart()),
                fmtDate(r.getSubscriptionExpiry()),
                r.isSubscriptionActive() ? "Active" : "Inactive",
                r.getStatus() != null ? r.getStatus().name() : "",
                reason,
                assigned,
                accepted,
                hot,
                warm,
                interested,
                cold,
                finals,
                Boolean.TRUE.equals(r.getIsLazy()) ? "Yes" : "No",
                str(r.getGstNumber()),
                str(r.getRegisteredBy())
        };

        writeRowCells(row, vals);
    }

    private static void writeRowCells(Row row, Object[] vals) {
        for (int col = 0; col < vals.length; col++) {
            Cell cell = row.createCell(col);
            Object v = vals[col];
            if (v instanceof Number) {
                cell.setCellValue(((Number) v).doubleValue());
            } else {
                cell.setCellValue(v != null ? String.valueOf(v) : "");
            }
        }
    }

    private static String str(String s) {
        return s != null ? s : "";
    }

    private static String fmtDateTime(LocalDateTime dt) {
        return dt != null ? DATE_TIME_FMT.format(dt) : "";
    }

    private static String fmtDate(LocalDate d) {
        return d != null ? DATE_FMT.format(d) : "";
    }
}
