package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SurveyList;

import lombok.Data;

@Data
public class AddSurveyRequestOld {

    private String communityId;
    private List<SurveyList> surveyList;

}
