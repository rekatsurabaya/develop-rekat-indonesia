package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class AddSurveySectionQuestionRequest {

    private String communityId;
    private Long surveyId;
    private Long sectionId;
    private List<SurveyQuestionnaireRequest> surveyQuestionnaireList;
}
