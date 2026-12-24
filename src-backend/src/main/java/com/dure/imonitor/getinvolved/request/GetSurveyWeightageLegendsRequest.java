package com.dure.imonitor.getinvolved.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class GetSurveyWeightageLegendsRequest {
 
	@NotNull
	private String communityId;
	
    private Long surveyId;
    
    private Long sectionId;
    
	 private Long languageId;
	
}
