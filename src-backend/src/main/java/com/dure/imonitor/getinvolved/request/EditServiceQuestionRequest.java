package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class EditServiceQuestionRequest {

    private String communityId;
    private Long serviceId;
    private List<EditServiceQuestionnaireRequest> serviceQuestionnaireList;
}
