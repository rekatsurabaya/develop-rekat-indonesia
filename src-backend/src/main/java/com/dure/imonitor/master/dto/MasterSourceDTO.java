package com.dure.imonitor.master.dto;

import lombok.Data;

@Data
public class MasterSourceDTO {
    String masterSourceId;
    String masterSource;
    String dataSource;
    String communityId;
    private Boolean isActive = Boolean.TRUE;
}
