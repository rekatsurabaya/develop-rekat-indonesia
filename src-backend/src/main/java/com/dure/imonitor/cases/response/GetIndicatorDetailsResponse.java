package com.dure.imonitor.cases.response;

import lombok.Data;

@Data
public class GetIndicatorDetailsResponse {

	private Integer totalOnboardCount;
	private Integer totalRegisterCount;
	private Integer totalReportBarrierCount;
	private Integer totalGuestUserCount;
}
