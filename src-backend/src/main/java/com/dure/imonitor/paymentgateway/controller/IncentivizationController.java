package com.dure.imonitor.paymentgateway.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.paymentgateway.request.GetUserListByMaxSurveyRequest;
import com.dure.imonitor.paymentgateway.response.GetUserListByMaxSurveyResponse;
import com.dure.imonitor.paymentgateway.service.IncentivizationService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/incentivization")
public class IncentivizationController {
	
	private static final Logger logger = LogManager.getLogger(IncentivizationController.class);
	
	//TODO: Need to uncomment once Token is Generated
	/*@Autowired
	private TokenManager tokenManager;*/
	
	@Autowired
	private IncentivizationService incentivizationService;
	
	@PostMapping("/getUserListByMaxSurvey")
	public ResponseDTO<GetUserListByMaxSurveyResponse> getUserListByMaxSurvey(//@RequestHeader(value = "accessToken") String accessToken,
			 @RequestBody GetUserListByMaxSurveyRequest getUserListByMaxSurveyRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("IncentivizationController - Inside getUserListByMaxSurvey method");

		ResponseDTO<GetUserListByMaxSurveyResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(incentivizationService.getUserListByMaxSurvey(getUserListByMaxSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_TOP_SURVEY_RAISERS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
}
