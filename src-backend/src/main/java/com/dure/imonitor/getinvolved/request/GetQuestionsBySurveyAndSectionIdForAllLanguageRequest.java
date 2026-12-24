package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetQuestionsBySurveyAndSectionIdForAllLanguageRequest {

	private String communityId;
	private Long surveyId;
	private Long sectionId;
}
