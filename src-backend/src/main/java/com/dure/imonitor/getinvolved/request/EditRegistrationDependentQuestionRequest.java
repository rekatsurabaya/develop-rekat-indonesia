package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditRegistrationDependentQuestionRequest {

    private Long questionId;
    private Long subQuestionId;
    private Long dependentSubQuestionId;
    private List<EditRegistrationDependentQuestion> dependentQuestionsList;
    private String communityId;
}
