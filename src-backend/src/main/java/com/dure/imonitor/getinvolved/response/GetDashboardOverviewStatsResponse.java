package com.dure.imonitor.getinvolved.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardOverviewStatsResponse {
	
	private Integer casesCount;
	
	private Integer peopleReportingCount;
	
	private Integer totalUsersCount;

}
