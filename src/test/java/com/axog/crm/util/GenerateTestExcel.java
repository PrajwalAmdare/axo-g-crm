package com.axog.crm.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

/**
 * Generates a blank leads_template.xlsx with only the header row.
 * Run via: mvn exec:java -Dexec.mainClass="com.axog.crm.util.GenerateTestExcel"
 */
public class GenerateTestExcel {

    public static void main(String[] args) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Leads");

        // Bold + colored header style
        CellStyle headerStyle = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] cols = {
            "customerName", "mobile", "alternativeMobile", "address",
            "pincode", "district", "state", "constructionWork", "budget", "area"
        };

        Row header = sheet.createRow(0);
        for (int i = 0; i < cols.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(cols[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000); // ~18 chars wide
        }

        String path = "leads_template.xlsx";
        try (FileOutputStream fos = new FileOutputStream(path)) {
            wb.write(fos);
        }
        wb.close();
        System.out.println("Created: " + new java.io.File(path).getAbsolutePath());
    }
}
