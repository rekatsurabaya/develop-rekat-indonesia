package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class RearrangeRegistrationQuestionsRequest {


    private String communityId;
    private Long questionId;
    private Long subQuestionId;
    private List<RegistrationQuestionSequence> registrationQuestionSequenceList;

}
