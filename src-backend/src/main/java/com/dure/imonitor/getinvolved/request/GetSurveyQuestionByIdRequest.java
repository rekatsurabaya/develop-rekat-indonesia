package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetSurveyQuestionByIdRequest {

	private String communityId;
	private Long sectionId;
	private Long surveyId;
	private Long languageId;
	private Long questionId;
	private Long subQuestionId;
}
