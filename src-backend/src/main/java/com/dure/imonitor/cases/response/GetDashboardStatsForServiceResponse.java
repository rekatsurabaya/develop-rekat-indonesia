package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseSetServiceCaseStatus;
import com.dure.imonitor.cases.pojo.CaseSetStatsForService;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardStatsForServiceResponse {

	private Long totalCount;
	private Long todayCount;
	private List<CaseSetStatsForService> caseSetStatsForServiceList;
	private List<CaseSetServiceCaseStatus> caseStatusTotalCounts;
	
}
