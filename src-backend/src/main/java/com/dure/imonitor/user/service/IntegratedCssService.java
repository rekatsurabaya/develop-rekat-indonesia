package com.dure.imonitor.user.service;

import com.dure.imonitor.user.dto.CommunityAggregationResponse;
import com.dure.imonitor.user.dto.CommunityQuestionAggregationRequest;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.UserMetricsRequest;
import com.dure.imonitor.user.response.UserMetricsResponse;

public interface IntegratedCssService {

	UserMetricsResponse getUserMetrics(UserMetricsRequest request);

	CommunityAggregationResponse aggregateResponseCaseCounts(CommunityQuestionAggregationRequest req);

		
	

}
