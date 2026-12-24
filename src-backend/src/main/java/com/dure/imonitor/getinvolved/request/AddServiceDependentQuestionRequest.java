package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.DependentQuestions;

import lombok.Data;

@Data
public class AddServiceDependentQuestionRequest {

    private Long serviceQuestionId;
    private Long subQuestionId;
    private List<DependentQuestions> dependentQuestionsList;
    private String communityId;
    private Long serviceId;
}
