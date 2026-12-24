package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneServiceQuestionsRequest {

	private String targetCommunityId;
	
	private Long serviceId;
	
	private Long languageId;
	
	private List<QuestionListServiceForCloning> questionList;
}
