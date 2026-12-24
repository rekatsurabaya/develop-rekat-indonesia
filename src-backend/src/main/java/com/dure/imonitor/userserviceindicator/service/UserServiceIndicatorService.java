package com.dure.imonitor.userserviceindicator.service;


import com.dure.imonitor.cases.request.DumpServiceIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.UserServiceIndicatorDataRequest;
import com.dure.imonitor.cases.response.UserServiceIndicatorDataResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface UserServiceIndicatorService {

	String dumpUserServiceIndicatorDataUsingCommunityId(
			DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO);


	UserServiceIndicatorDataResponse getUserServiceIndicatorData(UserServiceIndicatorDataRequest userServiceIndicatorDataRequest,
			UserDTO userDTO);



	

	

}
