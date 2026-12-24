package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.ServiceQuestionSequence;

import lombok.Data;

@Data
public class RearrangeServiceQuestionsRequest {

    private String communityId;
    private Long serviceId;
    private Long questionId;
    private Long subQuestionId;
    private List<ServiceQuestionSequence> serviceQuestionSequenceList;
}
