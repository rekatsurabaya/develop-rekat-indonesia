package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.ServiceList;

import lombok.Data;

@Data
public class BulkAddServiceRequest {

    private String communityId;
    private List<ServiceList> serviceList;
}
