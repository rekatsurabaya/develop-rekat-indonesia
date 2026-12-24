package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.ServiceSequence;

import lombok.Data;

@Data
public class RearrangeServicesRequest {

    private String communityId;
    private List<ServiceSequence> serviceSequenceList;
}
