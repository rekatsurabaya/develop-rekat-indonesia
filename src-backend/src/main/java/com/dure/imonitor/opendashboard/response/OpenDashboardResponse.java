package com.dure.imonitor.opendashboard.response;

import java.util.Map;

import lombok.Data;

@Data
public class OpenDashboardResponse {
	
	Map<String, Map<String, Integer>> barChartResult;
	Map<String, Integer> numberResult;
	Map<String, Integer> sumResult;
	Map<String, Map<String, Integer>> optionCountResult;
	Map<String, Map<String, Object>> latestRecord;
	Map<String, Integer> uniqueCount;
}
