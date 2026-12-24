package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class AddSurveyDependentQuestionRequest {
	private Long surveyId;
    private Long surveySectionQuestionId;
    private Long subQuestionId;
    private List<SurveyDependentQuestionsRequest> dependentQuestionsList;
    private String communityId;
}
