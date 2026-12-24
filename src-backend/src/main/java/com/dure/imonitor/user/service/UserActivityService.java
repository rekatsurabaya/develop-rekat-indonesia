package com.dure.imonitor.user.service;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserActivityRequest;
import com.dure.imonitor.user.request.UserActivityExcelGenerationRequest;
import com.dure.imonitor.user.request.UserCheckInRequest;
import com.dure.imonitor.user.request.UserCheckoutRequest;
import com.dure.imonitor.user.response.GetUserActivityResponse;
import com.dure.imonitor.user.response.UserActivityExcelGenerationResponse;

public interface UserActivityService {

	//String checkinUser(String communityId, String username, Long userId);
	
   

	//List<UserActivityData> getUserActivityDataByDateRange(Date fromDate, Date toDate);


	List<GetUserActivityResponse> getUserActivity(GetUserActivityRequest getUserActivityRequest);

	UserActivityExcelGenerationResponse userActivityExcelGeneration(
			UserActivityExcelGenerationRequest userActivityExcelGenerationRequest, UserDTO userDTO);

	//String checkinUser(String communityId, String username, Long userId, LocationDetails locationDetails);

	String checkinUser(UserCheckInRequest userCheckInRequest);
	
	String checkoutUser(UserCheckoutRequest userCheckoutRequest);

	Map<String,Object> isUserCheckedInToday(String communityId, Long userId);

	void automaticCheckout();
}
