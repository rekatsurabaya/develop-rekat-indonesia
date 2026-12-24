package com.dure.imonitor.rasabot.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetMonthDashboardChartDataRequest {

	private String communityId;
	private String year;
	private String month;
	private Boolean reportedUser = Boolean.FALSE;
	private List<String> roleType=  Constants.ROLE_TYPE;
	
}
