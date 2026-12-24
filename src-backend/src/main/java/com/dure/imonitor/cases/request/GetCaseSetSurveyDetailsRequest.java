package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetCaseSetSurveyDetailsRequest {

	@NotNull(message = "CaseSetSurveyId cannot be blank")
	private Long caseSetSurveyId;

	@NotNull(message = "LanguageId cannot be null")
	private Long languageId;
	
	private Boolean multipleSections = Boolean.FALSE;

}
