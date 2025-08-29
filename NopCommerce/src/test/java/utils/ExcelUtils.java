package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;

public class ExcelUtils {

    /**
     * Reads test data from Excel file and returns as 2D Object array.
     *
     * @param filePath  Path of the Excel file (e.g. src/test/resources/TestData.xlsx)
     * @param sheetName Sheet name (e.g. "RegistrationData" or "LoginData")
     * @return Object[][] containing all rows and columns (excluding header row)
     */
    public static Object[][] getSheetData(String filePath, String sheetName) {
        Object[][] data = null;

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            int rowCount = sheet.getPhysicalNumberOfRows();     // total rows
            int colCount = sheet.getRow(0).getPhysicalNumberOfCells(); // total columns

            data = new Object[rowCount - 1][colCount]; // Exclude header row

            // Loop rows (start from 1 to skip headers)
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);

                    // Convert all cell values to String
                    if (cell == null) {
                        data[i - 1][j] = "";
                    } else {
                        cell.setCellType(CellType.STRING);
                        data[i - 1][j] = cell.getStringCellValue();
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return data;
    }
}

