package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.constants.Constants;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SurveyExcelGenerationRequest {
	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;
	
	
	Boolean scheduledFlag=Boolean.FALSE;
	
	private Long surveyId;
	
	private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
	
	private List<Long> sectionIds;

	private Long roleId;

	private GlobalFilters globalFilters;
}
