package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditSurveyDependentQuestionRequest {

    private Long surveySectionQuestionId;
    private Long subQuestionId;
    private Long dependentSubQuestionId;
    private List<EditSurveyDependentQuestion> dependentQuestionList;
    private String communityId;
    private Long surveyId;
	
}
