package com.dure.imonitor.opendashboard.service;

import java.util.Map;

import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.response.OpenDashboardResponse;

public interface DashboardChartService {

//	Map<String, Integer> getChartData(OpenDashboardRequest openDashboardRequest);

	OpenDashboardResponse getAggregatedQuestionSum(OpenDashboardRequest request);

}
