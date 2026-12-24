package com.dure.imonitor.user.service;


import java.util.List;

import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetClicksCountSummaryRequest;
import com.dure.imonitor.user.request.GetClicksDataSummaryRequest;
import com.dure.imonitor.user.request.UserMediaAnalyticsRequest;
import com.dure.imonitor.user.response.ClicksCountSummaryResponseWrapper;
import com.dure.imonitor.user.response.ClicksDataSummaryResponse;
import com.dure.imonitor.user.response.UserMediaAnalyticsResponse;

import jakarta.validation.Valid;


public interface UserMediaAnalyticsService {

	public UserMediaAnalyticsResponse saveUserDetailsOnClicks(UserMediaAnalyticsRequest userMediaAnalyticsRequest,
			UserDTO userDTO);
	


//ClicksCountSummaryResponse getClicksSummary(GetClicksCountSummaryRequest request);



public List<ClicksDataSummaryResponse> getClicksDataSummary(@Valid GetClicksDataSummaryRequest request);

ClicksCountSummaryResponseWrapper getClicksSummary(GetClicksCountSummaryRequest request);



   
}
