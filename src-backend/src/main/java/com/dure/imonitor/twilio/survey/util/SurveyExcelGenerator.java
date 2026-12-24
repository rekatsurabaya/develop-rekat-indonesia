package com.dure.imonitor.twilio.survey.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;

public class SurveyExcelGenerator {

	public static ByteArrayInputStream customersToExcel(List<CaseSetSurvey> surveys, SurveyService service,
			TwilioRequestResponse requestResponse, CaseSetSurveyService caseSetSurveyService) throws IOException {
		List<String> COLUMNs = new ArrayList<String>();
		COLUMNs.add("Survey From");
		COLUMNs.add("Type");
		COLUMNs.add("Start time");
		COLUMNs.add("End time");
		List<SurveySectionQuestions> surveySectionQuestionsList = service.getSurveySectionQuestionsBySurvey(
				requestResponse.getCommunityId(), requestResponse.getSectionId(), requestResponse.getCaseSurveyId(),requestResponse.getLanguage());
		Set<String> questions = new HashSet<String>();
		for (CaseSetSurvey survey : surveys) {
			for (QuestionResponse questionResponse : survey.getQuestionResponse())
				questions.add(questionResponse.getQuestion());
		}

		for (SurveySectionQuestions dependentQuestions : surveySectionQuestionsList) {
			int i = 0;
			if (dependentQuestions.getQuestion() != null && dependentQuestions.getIsActive()) {
				List<SurveyDependentQuestions> surveyDependentQuestions = caseSetSurveyService
						.getSurveyDependentQuestionsByQuestionId(dependentQuestions.getSurveySectionQuestionId(),
								dependentQuestions.getLanguageId());

				for (SurveyDependentQuestions deptQt : surveyDependentQuestions) {
					i = 1;
					COLUMNs.add(deptQt.getTitle() != null ? deptQt.getTitle() : deptQt.getQuestion());
				}
				if (i == 0)
					COLUMNs.add(dependentQuestions.getTitle() != null ? dependentQuestions.getTitle()
							: dependentQuestions.getQuestion());
			}
			i = 0;
		}

		Workbook workbook = new XSSFWorkbook();
		ByteArrayOutputStream out = new ByteArrayOutputStream();

		Sheet sheet = workbook.createSheet("Surveys");

		Font headerFont = workbook.createFont();
		headerFont.setBold(true);
		headerFont.setColor(IndexedColors.MAROON.getIndex());

		CellStyle headerCellStyle = workbook.createCellStyle();
		headerCellStyle.setFont(headerFont);

		// Row for Header
		Row headerRow = sheet.createRow(0);

		// Header
		AtomicInteger index = new AtomicInteger();
		for (String col : COLUMNs) {

			Cell cell = headerRow.createCell(index.getAndIncrement());
			cell.setCellValue(col);
			cell.setCellStyle(headerCellStyle);
		}

		int rowIdx = 1;

		for (CaseSetSurvey survey : surveys) {
			Row row = sheet.createRow(rowIdx++);
			row.createCell(0).setCellValue(survey.getFromNumber());

			row.createCell(1).setCellValue(survey.getServiceType());
			row.createCell(2).setCellValue(survey.getStartTime());
			row.createCell(3).setCellValue(survey.getEndTime());
			index = new AtomicInteger(4);

			for (QuestionResponse question : survey.getQuestionResponse()) {

				if (survey.getQuestionResponse() != null) {
					List<QuestionResponse> questionCheck = survey.getQuestionResponse().stream()
							.filter(i -> question.getQuestion().equals(i.getQuestion())).collect(Collectors.toList());
					row.createCell(index.getAndIncrement())
							.setCellValue(questionCheck != null && questionCheck.size() > 0
									&& questionCheck.get(0).getResponse() != null
									&& questionCheck.get(0).getResponse().getValue() != null
									&& questionCheck.get(0).getResponse().getValue().size() > 0

											? questionCheck.get(0).getResponse().getValue().get(0).toString()
											: "");

				}
			}
		}

		workbook.write(out);
		return new ByteArrayInputStream(out.toByteArray());

	}
}