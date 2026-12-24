package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import com.dure.imonitor.getinvolved.request.SurveyQuestionnaireRequest;

import lombok.Data;

@Data
public class SurveySectionQuestionsList {

    private List<SurveyQuestionnaireRequest> surveyQuestionnaireList;
}
