package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetSurveyEvidenceCaptureFlagsRequest {
	
	private String communityId;
	
	private Long surveyId;
	
	private Long languageId;

}
