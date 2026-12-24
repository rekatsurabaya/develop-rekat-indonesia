package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditServiceDependentQuestionRequest {

    private Long questionId;
    private Long subQuestionId;
    private Long dependentSubQuestionId;
    private List<EditServiceDependentQuestion> dependentQuestionList;
    private String communityId;
    private Long serviceId;

}
