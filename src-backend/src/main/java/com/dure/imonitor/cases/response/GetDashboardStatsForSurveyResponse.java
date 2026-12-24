package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseSetStatsForSurvey;
import com.dure.imonitor.cases.pojo.CaseSetSurveySubmission;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardStatsForSurveyResponse {

	private Long totalCount;
	private Long todayCount;
	private List<CaseSetStatsForSurvey> caseSetStatsForSurveyList;
	private List<CaseSetSurveySubmission> submissionTypeTotalCounts;
}
