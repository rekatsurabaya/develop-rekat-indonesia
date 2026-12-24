package com.dure.imonitor.opendashboard.request;

import lombok.Data;

@Data
public class StatusRequest {
    private String communityId;
    private Long serviceId;
    private Long questionId = 1254L;
    private String commonIdentifier = "Status";
    private Integer languageId = 1;
}
