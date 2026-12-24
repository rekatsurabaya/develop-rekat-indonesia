package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class AssignResponderToCaseIdRequest {

	private String communityId;
	private Long responderId;
	private Long assignBy;
	private Long caseId;
}
