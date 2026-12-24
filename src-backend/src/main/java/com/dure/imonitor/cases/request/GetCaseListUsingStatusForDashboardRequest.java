package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetCaseListUsingStatusForDashboardRequest {

	private String communityId;
	private String status;
	private Integer languageId;
}
