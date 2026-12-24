package com.dure.imonitor.cases.pojo;

import lombok.Data;

@Data
public class DashboardTotalCounts {

	private Long totalCount;
	private Long openCount;
	private Long rejectedCount;
	private Long resolvedCount;
	private Long unresolvedCount;
	private Long escalatedCount;
	private Long declinedCount;
	private Long deactivatedCount;
	private Long confirmedCount;
	private Long nonconfirmedCount;
	private Long validatedCount;

}
