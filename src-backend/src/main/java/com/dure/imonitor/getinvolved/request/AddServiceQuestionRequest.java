package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class AddServiceQuestionRequest {

    private String communityId;
    private Long serviceId;
    private Long sectionId;
    private List<ServiceQuestionnaireRequest> serviceQuestionnaireList;
}
