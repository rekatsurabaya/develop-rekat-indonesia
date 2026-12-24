package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ServiceList {

    private List<ServiceDetails> serviceDetailsList;
    private List<ServiceQuestionsList> serviceQuestionsList;
}
