package com.dure.imonitor.project.response;

import lombok.Data;

@Data
public class BackfillProjectIdsResponse {

	private Long projectId;
	private String projectCode;
	private long serviceCasesUpdated;
	private long surveyCasesUpdated;
	private long casesAggregatedUpdated;
	private long surveyAggregatedUpdated;
	private String message;
}
