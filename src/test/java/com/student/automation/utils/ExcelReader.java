package com.student.automation.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public final class ExcelReader {

    private ExcelReader() {
    }

    public static Object[][] read(String resourcePath, String sheetName) {
        try (InputStream input = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("File tidak ditemukan: " + resourcePath);
            }
            try (Workbook workbook = WorkbookFactory.create(input)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalStateException("Sheet tidak ditemukan: " + sheetName);
                }
                DataFormatter formatter = new DataFormatter();
                int columns = sheet.getRow(0).getLastCellNum();
                List<Object[]> data = new ArrayList<>();
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) {
                        continue;
                    }
                    Object[] values = new Object[columns];
                    for (int c = 0; c < columns; c++) {
                        // Sel kosong otomatis menjadi string kosong
                        values[c] = formatter.formatCellValue(row.getCell(c));
                    }
                    data.add(values);
                }
                return data.toArray(new Object[0][]);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca file Excel: " + resourcePath, e);
        }
    }
}
