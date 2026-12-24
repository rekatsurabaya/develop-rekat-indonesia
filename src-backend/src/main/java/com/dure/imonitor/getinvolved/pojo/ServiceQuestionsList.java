package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import com.dure.imonitor.getinvolved.request.ServiceQuestionnaireRequest;

import lombok.Data;

@Data
public class ServiceQuestionsList {

    private List<ServiceQuestionnaireRequest> serviceQuestionDetailsList;
}
