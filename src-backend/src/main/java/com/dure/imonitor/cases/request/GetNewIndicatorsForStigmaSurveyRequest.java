package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetNewIndicatorsForStigmaSurveyRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be null")
	private Long languageId;
	
	private Long surveyId;

}