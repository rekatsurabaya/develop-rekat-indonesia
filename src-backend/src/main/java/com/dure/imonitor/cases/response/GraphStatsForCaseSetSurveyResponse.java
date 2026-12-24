package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GraphStatsForCaseSetSurveyResponse {

	private String submissionDate;
	private String submissionType;
	private Long totalCount;

}
