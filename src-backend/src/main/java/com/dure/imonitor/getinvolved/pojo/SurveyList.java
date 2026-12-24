package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SurveyList {

    private List<SurveyDetails> surveyDetailsList;
    private List<SectionList> sectionList;
}
