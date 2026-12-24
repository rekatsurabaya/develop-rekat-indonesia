package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SurveySequence;

import lombok.Data;

@Data
public class RearrangeSurveysRequest {

    private String communityId;
    private List<SurveySequence> surveySequenceList;
}
