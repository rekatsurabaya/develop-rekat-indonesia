package com.dure.imonitor.paymentgateway.service;

import com.dure.imonitor.paymentgateway.request.GetUserListByMaxSurveyRequest;
import com.dure.imonitor.paymentgateway.response.GetUserListByMaxSurveyResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface IncentivizationService {

	GetUserListByMaxSurveyResponse getUserListByMaxSurvey(GetUserListByMaxSurveyRequest getUserListByMaxSurveyRequest,
			UserDTO userDTO);

}
