import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;

public class CreateTestExcel {
    public static void main(String[] args) throws Exception {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Leads");
        
        // Header
        Row header = sheet.createRow(0);
        String[] headers = {"Name", "Mobile", "Alt Mobile", "Address", "Pincode", "District", "State", "Work", "Budget", "Area"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }
        
        // Data 1
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("John Doe");
        row1.createCell(1).setCellValue("9988776655");
        row1.createCell(2).setCellValue("");
        row1.createCell(3).setCellValue("123 Main St");
        row1.createCell(4).setCellValue("440001");
        row1.createCell(5).setCellValue("Nagpur");
        row1.createCell(6).setCellValue("Maharashtra");
        row1.createCell(7).setCellValue("Construction Work");
        row1.createCell(8).setCellValue("1000000");
        row1.createCell(9).setCellValue("Sadar");
        
        // Data 2 (missing name to test validation)
        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("");
        row2.createCell(1).setCellValue("9988776644");
        
        try (FileOutputStream fileOut = new FileOutputStream("test_upload.xlsx")) {
            wb.write(fileOut);
        }
        wb.close();
        System.out.println("Excel file created.");
    }
}
