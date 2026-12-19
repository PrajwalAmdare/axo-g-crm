package com.axog.crm.util;

import com.axog.crm.dto.response.LeadResponse;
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
 * Generates formatted .xlsx workbooks for filtered lead exports
 * in either essential ("imp") or detailed ("full") layout without AWT dependencies.
 */
public final class LeadExcelExporter {

    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] BASIC_HEADERS = {
            "Lead ID", "Created Date", "Customer Name", "Primary Mobile",
            "Alternative Mobile", "State", "District", "Construction Work",
            "Budget", "Lead Status"
    };

    private static final int[] BASIC_COL_WIDTHS = {
            2800, 3800, 6400, 4200,
            4200, 4400, 4400, 6200,
            4000, 4400
    };

    private static final String[] FULL_HEADERS = {
            "Lead ID", "Created Date", "Customer Name", "Primary Mobile", "Alternative Mobile",
            "Lead Source", "State", "District", "Pincode", "Full Address",
            "Construction Work", "Work Area (Sq. ft)", "Work Date", "Budget",
            "Assigned Agent", "Total Contractors Sent", "Last Contractor Sent", "Last Sent At",
            "Lead Status", "Reminder Date", "Note / Remarks"
    };

    private static final int[] FULL_COL_WIDTHS = {
            2800, 3800, 6400, 4200, 4200,
            4000, 4400, 4400, 2800, 7600,
            6200, 4200, 3400, 4000,
            5200, 4200, 5600, 3800,
            4400, 3800, 7600
    };

    private LeadExcelExporter() {
    }

    public static byte[] export(List<LeadResponse> leads, String density) {
        boolean basic = "imp".equalsIgnoreCase(density);
        String[] headers = basic ? BASIC_HEADERS : FULL_HEADERS;
        int[] colWidths = basic ? BASIC_COL_WIDTHS : FULL_COL_WIDTHS;

        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Leads");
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

            int rowIdx = 1;
            if (leads != null) {
                for (LeadResponse l : leads) {
                    Row row = sheet.createRow(rowIdx++);
                    writeLeadRow(row, l, basic);
                }
            }

            int lastRow = Math.max(0, rowIdx - 1);
            sheet.setAutoFilter(new CellRangeAddress(0, lastRow, 0, headers.length - 1));

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate lead Excel export", e);
        }
    }

    private static void writeLeadRow(Row row, LeadResponse l, boolean basic) {
        Object[] vals;
        if (basic) {
            vals = new Object[] {
                    l.getId(),
                    fmtDateTime(l.getCreatedAt()),
                    dashIfBlank(l.getCustomerName()),
                    dashIfBlank(l.getMobile()),
                    dashIfBlank(l.getAlternativeMobile()),
                    dashIfBlank(l.getState()),
                    dashIfBlank(l.getDistrict()),
                    dashIfBlank(l.getConstructionWork()),
                    dashIfBlank(l.getBudget()),
                    l.getStatus() != null ? l.getStatus().name() : "—"
            };
        } else {
            vals = new Object[] {
                    l.getId(),
                    fmtDateTime(l.getCreatedAt()),
                    dashIfBlank(l.getCustomerName()),
                    dashIfBlank(l.getMobile()),
                    dashIfBlank(l.getAlternativeMobile()),
                    dashIfBlank(l.getSource()),
                    dashIfBlank(l.getState()),
                    dashIfBlank(l.getDistrict()),
                    dashIfBlank(l.getPincode()),
                    dashIfBlank(l.getAddress()),
                    dashIfBlank(l.getConstructionWork()),
                    dashIfBlank(l.getWorkArea()),
                    dashIfBlank(WorkDateNormalizer.normalizeLenient(l.getWorkDate())),
                    dashIfBlank(l.getBudget()),
                    dashIfBlank(l.getAssignedEmployeeName()),
                    l.getTotalContractorsSent() != null ? l.getTotalContractorsSent() : 0L,
                    dashIfBlank(l.getLastContractorName()),
                    fmtDateTime(l.getLastSentAt()),
                    l.getStatus() != null ? l.getStatus().name() : "—",
                    fmtDate(l.getFollowUpDate()),
                    dashIfBlank(l.getNote())
            };
        }

        for (int col = 0; col < vals.length; col++) {
            Cell cell = row.createCell(col);
            Object v = vals[col];
            if (v instanceof Number) {
                cell.setCellValue(((Number) v).doubleValue());
            } else {
                cell.setCellValue(v != null ? String.valueOf(v) : "—");
            }
        }
    }

    private static String dashIfBlank(String s) {
        return (s != null && !s.trim().isEmpty()) ? s : "—";
    }

    private static String fmtDateTime(LocalDateTime dt) {
        return dt != null ? dt.format(SHORT_DATE_FMT) : "—";
    }

    private static String fmtDate(LocalDate d) {
        return d != null ? d.format(SHORT_DATE_FMT) : "—";
    }
}
