package com.dure.imonitor.core.utils;

import java.io.File;
import java.io.FileInputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
 

public class ExcelToJSONConverter {
 
    private ObjectMapper mapper = new ObjectMapper();
 
    /**
     * Method to convert excel sheet data to JSON format
     * 
     * @param excel
     * @return
     */
    public JsonNode excelToJson(File excel) {
        // hold the excel data sheet wise
        ObjectNode excelData = mapper.createObjectNode();
        FileInputStream fis = null;
        Workbook workbook = null;
        try {
   
        	
    		
            fis = new FileInputStream(excel);
 
            String filename = excel.getName().toLowerCase();
            if (filename.endsWith(".xls") || filename.endsWith(".xlsx")) {
                // creating workbook object based on excel file format
                if (filename.endsWith(".xls")) {
                    workbook = new HSSFWorkbook(fis);
                } else {
                    workbook = new XSSFWorkbook(fis);
                }
 
                // Reading each sheet one by one
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    Sheet sheet = workbook.getSheetAt(i);
                    String sheetName = sheet.getSheetName();
 
                    List<String> headers = new ArrayList<String>();
                    ArrayNode sheetData = mapper.createArrayNode();
                    // Reading each row of the sheet
                    for (int j = 0; j <= sheet.getLastRowNum(); j++) {
                        Row row = sheet.getRow(j);
                        if (j == 0) {
                            // reading sheet header's name
                            for (int k = 0; k < row.getLastCellNum(); k++) {
                                headers.add(row.getCell(k).getStringCellValue());
                            }
                        } else {
                            // reading work sheet data
                            ObjectNode rowData = mapper.createObjectNode();
                            for (int k = 0; k < headers.size(); k++) {
                                Cell cell = row.getCell(k);
                                
                              
                                String headerName = headers.get(k);
                                if(k==6 && cell != null) {
                                	DateFormat df = new SimpleDateFormat("dd/MM/yyyy");

                                    // Get the date today using cell.getDateCellValue() 
                                    Date today = cell.getDateCellValue();       
                                    // Using DateFormat format method we can create a string 
                                    // representation of a date with the defined format.
                                    String reportDate = df.format(today);
                                    rowData.put(headerName, reportDate);
                                }
                                if (cell != null && k!=6) {
                                    switch (cell.getCellType()) {
                                    case FORMULA:
                             
                                        rowData.put(headerName, cell.getCellFormula());
                                        break;
                                    case BOOLEAN:
                                        rowData.put(headerName, cell.getBooleanCellValue());
                                        break;
                                    case NUMERIC:
                                    	DataFormatter fmt = new DataFormatter();

                                    	// Once per cell
                                    	//String valueAsSeenInExcel = fmt.formatCellValue(cell);
                                        rowData.put(headerName, fmt.formatCellValue(cell));
                                        break;
                                    case BLANK:
                                        rowData.put(headerName, "");
                                        break;
                                    default:
                                        rowData.put(headerName, cell.getStringCellValue());
                                        break;
                                    }
                                } else if(k!=6){
                                    rowData.put(headerName, "");
                                }
                            }
                            sheetData.add(rowData);
                        }
                    }
                    excelData.set(sheetName, sheetData);
                }
               
            } else {
                throw new IllegalArgumentException("File format not supported.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return excelData; 
    }
}
 