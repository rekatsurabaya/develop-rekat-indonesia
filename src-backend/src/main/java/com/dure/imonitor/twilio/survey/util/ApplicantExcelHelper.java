package com.dure.imonitor.twilio.survey.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.twilio.survey.models.ApplicantHolder;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.Profile;

public class ApplicantExcelHelper {
	public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
	static String[] HEADERs = {
			"Phone Number" };
	static String SHEET = "applicants";

	public static boolean hasExcelFormat(MultipartFile file) {

		if (!TYPE.equals(file.getContentType())) {
			return false;
		}

		return true;
	}

	public static ApplicantHolder excelToApplicants(InputStream is) {
		List<String> phoneNumbers = new ArrayList<String>();
		String template=null;
		try {
			Workbook workbook = new XSSFWorkbook(is);

			Sheet sheet = workbook.getSheet(SHEET);
			Iterator<Row> rows = sheet.iterator();

			List<User> users = new ArrayList<User>();

			int rowNumber = 0;
			 

		        // get the text that appears in the cell by getting the cell value and applying any data formats (Date, 0.00, 1.23e9, $1.23, etc)
			 
			while (rows.hasNext()) {
				Row currentRow = rows.next();
				Iterator<Cell> cellsInRow = currentRow.iterator();
				
				// skip header
				
				

			

				User user = new User();

				int cellIdx = 0;
				while (cellsInRow.hasNext()) {
					Cell currentCell = cellsInRow.next();
					currentCell.setCellType(CellType.STRING);
					if (user.getProfile() == null)
						user.setProfile(new Profile());
					switch (cellIdx) {
					case 0:
						if (currentCell.getStringCellValue() != null && currentCell.getStringCellValue()!="" && currentCell.getRowIndex()==0 && currentCell.getColumnIndex()==0)
							template = currentCell.getStringCellValue();
						else if (currentCell.getStringCellValue() != null && currentCell.getStringCellValue()!="")
							phoneNumbers.add("+" +currentCell.getStringCellValue());
						break;

//					case 1:
//						user.setUserType(currentCell.getStringCellValue());
//						break;
//
//					case 2:
//						user.setCommunityId(currentCell.getStringCellValue());
//						break;
//
//					case 3:
//						user.getProfile().setFirstName(currentCell.getStringCellValue());
//						break;
//
//					case 4:
//						user.getProfile().setLastName(currentCell.getStringCellValue());
//						break;
//
//					case 5:
//						user.getProfile().setNickName(currentCell.getStringCellValue());
//						break;
//
//					case 6:
//						user.getProfile().setPhoneNumber(currentCell.getStringCellValue());
//						break;
//
//					case 7:
//						user.getProfile().setAge(currentCell.getStringCellValue());
//						break;
//
//					case 8:
//						user.getProfile().setGender(currentCell.getStringCellValue());
//						break;
//
//					case 9:
//						user.setPreferredLangugeId(currentCell.getNumericCellValue()!=0?(long) currentCell.getNumericCellValue():1);
//						break;
					default:
						break;
					}

					cellIdx++;
				}
				user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
				if (user.getProfile().getPhoneNumber() != null)
					phoneNumbers.add(user.getProfile().getPhoneNumber());
				users.add(user);
			}

			return new ApplicantHolder(phoneNumbers,template);
		} catch (IOException e) {
			throw new RuntimeException("fail to parse Excel file: " + e.getMessage());
		}
	}
}