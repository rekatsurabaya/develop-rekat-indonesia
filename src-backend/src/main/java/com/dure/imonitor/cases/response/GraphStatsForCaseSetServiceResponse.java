package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GraphStatsForCaseSetServiceResponse {

	private String submissionDate;
	private String caseStatus;
	private Long totalCount;

}
