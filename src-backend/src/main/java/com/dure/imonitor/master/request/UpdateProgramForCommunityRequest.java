package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class UpdateProgramForCommunityRequest {

private Long id;
private String programName;
private Boolean isActive;

}
