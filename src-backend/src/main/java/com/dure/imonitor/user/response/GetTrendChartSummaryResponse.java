package com.dure.imonitor.user.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetTrendChartSummaryResponse {

	public GetTrendChartSummaryResponse(Map<String, Long> dateToUserCount) {
		
	}

	public GetTrendChartSummaryResponse() {
		// TODO Auto-generated constructor stub
	}

	private Map<String,Long>daily ;
	
	private Map<String,Long>fortnightly ;
	
	
	
	
}
