package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneSurveyQuestionsRequest {

	private String targetCommunityId;
	
	private Long surveyId;
	
	private Long languageId;
	
	private Long sectionId;
	
	private List<QuestionListSurveyForCloning> questionList;

}
