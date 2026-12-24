package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SectionDetails;

import lombok.Data;

@Data
public class AddSectionAndSectionQuestionRequest {

    private String communityId;
    private Long surveyId;
    private List<SectionDetails> sectionDetailsList;
    private List<SurveyQuestionnaireRequest> surveyQuestionnaireList;
}
