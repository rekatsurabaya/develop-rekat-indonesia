package com.dure.imonitor.opendashboard.response;

import lombok.Data;

@Data
public class StatusCount {
    private String status;
    private Integer count;
}