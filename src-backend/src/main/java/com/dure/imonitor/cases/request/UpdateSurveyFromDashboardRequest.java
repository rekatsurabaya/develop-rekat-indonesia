package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.SectionWiseQuestions;

import lombok.Data;

@Data
public class UpdateSurveyFromDashboardRequest {
	private String communityId;
	private Long languageId;
	private Long surveyId;
	private List<SectionWiseQuestions> sectionWiseQuestions;
	private Boolean newCode = Boolean.FALSE;
}
