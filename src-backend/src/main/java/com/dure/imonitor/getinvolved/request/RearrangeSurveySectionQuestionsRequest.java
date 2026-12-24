package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.SectionQuestionSequence;

import lombok.Data;

@Data
public class RearrangeSurveySectionQuestionsRequest {

    private String communityId;
    private Long surveyId;
    private Long sectionId;
    private Long questionId;
    private Long subQuestionId;
    private List<SectionQuestionSequence> sectionQuestionSequenceList;

}
