package com.dure.imonitor.opendashboard.response;

import java.util.List;

import lombok.Data;

@Data
public class ServiceIdCounter {
    private Long serviceId;
    private String serviceName;
    private List<StatusCount> statusCounts;
    private Integer totalCount;
}
