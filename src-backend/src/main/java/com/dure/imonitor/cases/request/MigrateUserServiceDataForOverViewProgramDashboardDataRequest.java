package com.dure.imonitor.cases.request;

import lombok.Data;


@Data
public class MigrateUserServiceDataForOverViewProgramDashboardDataRequest {
	private Long id;
	private String communityId;
	private OverviewProgramDashboardDataMigrate overViewProgramDashboardData;
}
