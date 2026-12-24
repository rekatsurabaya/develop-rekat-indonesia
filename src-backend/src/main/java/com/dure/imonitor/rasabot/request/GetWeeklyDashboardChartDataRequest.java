package com.dure.imonitor.rasabot.request;

import java.util.Date;

import lombok.Data;

@Data
public class GetWeeklyDashboardChartDataRequest {

	private String communityId;
	private Date startDate;
	private Date endDate;
	private Boolean dateFlag = Boolean.FALSE;
	
}
