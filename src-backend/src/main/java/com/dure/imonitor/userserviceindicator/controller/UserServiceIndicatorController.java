package com.dure.imonitor.userserviceindicator.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.request.DumpServiceIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.UserServiceIndicatorDataRequest;
import com.dure.imonitor.cases.response.UserServiceIndicatorDataResponse;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.userserviceindicator.service.UserServiceIndicatorService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/userServiceIndicatorService")
public class UserServiceIndicatorController {

	private static final Logger logger = LogManager.getLogger(UserServiceIndicatorController.class);
	
	@Autowired
	UserServiceIndicatorService userServiceIndicatorService;

	
	@PostMapping("/dumpUserServiceIndicatorDataUsingCommunityId")
	public ResponseDTO<String> dumpUserServiceIndicatorDataUsingCommunityId(@RequestBody DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserServiceIndicatorController - Inside dumpUserServiceIndicatorDataUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(userServiceIndicatorService.dumpUserServiceIndicatorDataUsingCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest,userDTO));
					responseDTO.setMessage("User Service Indicator Data Migrated..!");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getUserServiceIndicatorData")
	public ResponseDTO<UserServiceIndicatorDataResponse> getUserServiceIndicatorData(@RequestBody UserServiceIndicatorDataRequest userServiceIndicatorDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserServiceIndicatorController - Inside getUserServiceIndicatorData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<UserServiceIndicatorDataResponse> responseDTO = new ResponseDTO<UserServiceIndicatorDataResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(userServiceIndicatorService.getUserServiceIndicatorData(userServiceIndicatorDataRequest,userDTO));
					responseDTO.setMessage(DashboardMessages.MSG_SERVICE_INDICATOR_DATA);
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