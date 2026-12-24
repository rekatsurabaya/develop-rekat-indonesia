package com.dure.imonitor.opendashboard.response;

import java.util.List;

import lombok.Data;

@Data
public class StatusResponseResult {
    private List<ServiceIdCounter> byServiceId;
    private List<ProjectResponseCounter> byProjectResponse;
}

