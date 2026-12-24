package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetCaseSetSurveyByUserIdRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

	@NotNull(message = "UserId cannot be blank")
	private Long userId;
	
	private String socialUID;
	
	private Boolean multipleSections = Boolean.FALSE;
	
	
}
