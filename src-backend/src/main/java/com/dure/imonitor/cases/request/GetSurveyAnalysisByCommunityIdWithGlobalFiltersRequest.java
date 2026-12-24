package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;
	
	private Long selectedLanguage;
	
	private GlobalFilters globalFilters; 
	
	private Boolean limitToApply = false;
	
	private Integer limitFrom;
	
	private Integer limitTo;

	private Long roleId;

}
