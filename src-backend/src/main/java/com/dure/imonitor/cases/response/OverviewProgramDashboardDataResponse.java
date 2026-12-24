package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.OverviewProgramDashboardData;

import lombok.Data;

@Data
public class OverviewProgramDashboardDataResponse {
	private List<OverviewProgramDashboardData> overviewProgramDashboardData;
}
