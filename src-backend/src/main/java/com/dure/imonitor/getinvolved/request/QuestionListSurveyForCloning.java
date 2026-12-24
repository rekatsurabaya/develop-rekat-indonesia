package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class QuestionListSurveyForCloning {

	private String communityId;
	private Long languageId;
	private Long surveyId;
	private Long sectionId;
	private List<Long> questions;

}
