package com.dure.imonitor.user.response;

import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class GetCihrUserTrendChartResponse {

	private Map<String,Set<Long>> activeUserMonthWise;
	private Map<String,Set<Long>> inActiveUserMonthWise;
	
}
