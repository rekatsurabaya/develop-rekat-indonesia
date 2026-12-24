package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetCaseListForDashboardRequest {

	private String communityId;
	private Long languageId;
	private Long selectedLanguage;
	private Long keyPopulationQuestionId;
	private Long genderQuestionId;
}
