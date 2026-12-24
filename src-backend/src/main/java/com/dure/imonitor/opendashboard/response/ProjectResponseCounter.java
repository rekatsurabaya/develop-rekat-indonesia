package com.dure.imonitor.opendashboard.response;

import java.util.List;

import lombok.Data;

@Data
public class ProjectResponseCounter {
    private String projectResponse;
    private List<StatusCount> statusCounts;
    private Integer totalCount;
}
