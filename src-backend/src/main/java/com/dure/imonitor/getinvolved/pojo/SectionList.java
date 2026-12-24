package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SectionList {

    private List<SectionDetails> sectionDetailsList;
    private List<SurveySectionQuestionsList> sectionQuestionsList;
}
