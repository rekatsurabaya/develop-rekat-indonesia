package com.dure.imonitor.core.constants;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelFileUtil {
    private static final Logger logger = LogManager.getLogger(ExcelFileUtil.class);

    private ExcelFileUtil() {
    }

    public static Workbook getWorkBook() {
        return new XSSFWorkbook();
    }

    public static CellStyle createCellStyle(Workbook workbook) {
        logger.info("Calling ExcelFileUtil - Inside createCellStyle method");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        XSSFWorkbook xssfSheets = (XSSFWorkbook) workbook;
        XSSFFont font = xssfSheets.createFont();
        font.setBold(true);
        cellStyle.setFont(font);
        return cellStyle;
    }

    public static Cell createCellAtIndex(Row row, int cellIndex) {
        logger.info("Calling ExcelFileUtil - Inside createCellAtIndex method");
        Cell cell = row.createCell(cellIndex);
        CellStyle cellStyle = cell.getCellStyle();
        cellStyle.setWrapText(true);
        return cell;
    }

    public static void createCell(Row row, int cellIndex, String question, CellStyle cellStyle) {
        Cell cell = ExcelFileUtil.createCellAtIndex(row, cellIndex);
        cell.setCellValue(question);
        cell.setCellStyle(cellStyle);
    }
}
