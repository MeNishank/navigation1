package org.example.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;

public class ExcelUtility {

    // ✅ READ: Read one specific cell by row index and column name
    public static String readCell(String filePath, String sheetName,
                                  int rowIndex, String columnName) throws IOException {

        FileInputStream fis = new FileInputStream(new File(filePath));
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheet(sheetName);

        // Find column index from header row (row 0)
        Row headerRow = sheet.getRow(0);
        int colIndex = -1;
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (headerRow.getCell(i).getStringCellValue().equalsIgnoreCase(columnName)) {
                colIndex = i;
                break;
            }
        }

        // Read the cell value from data row (+1 to skip header)
        String value = "";
        if (colIndex != -1) {
            Row dataRow = sheet.getRow(rowIndex + 1);
            if (dataRow != null) {
                Cell cell = dataRow.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                value = getCellValue(cell);
            }
        }

        workbook.close();
        fis.close();
        System.out.println("[ExcelUtility] Read: " + columnName + " = " + value);
        return value;
    }

    // ✅ WRITE: Write Pass/Fail/Skipped result into Excel
    public static void writeCellData(String filePath, String sheetName,
                                     int rowIndex, String columnName, String value) throws IOException {

        FileInputStream fis = new FileInputStream(new File(filePath));
        Workbook workbook = new XSSFWorkbook(fis);
        fis.close();

        Sheet sheet = workbook.getSheet(sheetName);
        Row headerRow = sheet.getRow(0);

        // Find column index by name, create if not found
        int colIndex = -1;
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (headerRow.getCell(i).getStringCellValue().equalsIgnoreCase(columnName)) {
                colIndex = i;
                break;
            }
        }
        if (colIndex == -1) {
            colIndex = headerRow.getLastCellNum();
            headerRow.createCell(colIndex).setCellValue(columnName);
        }

        // Get or create the data row (+1 to skip header)
        Row dataRow = sheet.getRow(rowIndex + 1);
        if (dataRow == null) dataRow = sheet.createRow(rowIndex + 1);

        Cell cell = dataRow.createCell(colIndex);
        cell.setCellValue(value);

        // Save the file
        FileOutputStream fos = new FileOutputStream(new File(filePath));
        workbook.write(fos);
        fos.close();
        workbook.close();

        System.out.println("[ExcelUtility] Written: Row " + (rowIndex + 1) + " | " + columnName + " = " + value);
    }

    // ✅ HELPER: Convert any cell type to String
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC:
                double num = cell.getNumericCellValue();
                if (num == Math.floor(num)) return String.valueOf((long) num);
                return String.valueOf(num);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case BLANK:
            default:      return "";
        }
    }
}