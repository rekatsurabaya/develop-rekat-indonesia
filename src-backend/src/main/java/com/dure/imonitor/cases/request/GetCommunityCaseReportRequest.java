package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetCommunityCaseReportRequest {

	private String communityId;
	private Long caseId;
}
