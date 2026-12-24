package com.dure.imonitor;

import java.io.FileNotFoundException;

public class ExcelWithDropdown {

	public static void main(String args[]) throws FileNotFoundException {
		/*Workbook workbook = new HSSFWorkbook();
		Sheet sheet = workbook.createSheet("Data Validation");
		CellRangeAddressList addressList = new CellRangeAddressList(1, 1, 0, 0);
		DVConstraint dvConstraint = DVConstraint.createExplicitListConstraint(new String[] { "10", "20", "30" });
		DataValidation dataValidation = new HSSFDataValidation(addressList, dvConstraint);
		dataValidation.setSuppressDropDownArrow(false);
		CellRangeAddressList genderList = new CellRangeAddressList(1, 1, 1, 1);
		DVConstraint dvGenderConstraint = DVConstraint.createExplicitListConstraint(new String[] { "Male", "Female", "Transgender" });
		DataValidation genderDataValidation = new HSSFDataValidation(genderList, dvGenderConstraint);
		dataValidation.setSuppressDropDownArrow(false);
		sheet.addValidationData(dataValidation);
		sheet.addValidationData(genderDataValidation);
		CellRangeAddressList genderListN = new CellRangeAddressList(1, 1, 6, 6);
		DVConstraint dvGenderConstraintN = DVConstraint.createExplicitListConstraint(new String[] { "MaleN", "FemaleM", "TransgenderN" });
		DataValidation genderDataValidationN = new HSSFDataValidation(genderListN, dvGenderConstraintN);
		dataValidation.setSuppressDropDownArrow(false);
		sheet.addValidationData(dataValidation);
		sheet.addValidationData(genderDataValidation);
		sheet.addValidationData(genderDataValidationN);
		FileOutputStream fileOut = new FileOutputStream("C:\\Users\\Ashish\\Desktop\\Desktop Folder\\xlsx\\XLCellDropDown.xls");
		try {
			workbook.write(fileOut);
			fileOut.close();
		} catch (IOException e) {
			e.printStackTrace();
		}*/
	}
}
