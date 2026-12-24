package com.dure.imonitor.mongocharts.controller;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.mongocharts.request.AddMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.request.GetMongochartsConfigurationRequest;
import com.dure.imonitor.mongocharts.request.UpdateMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.response.GetMongochartsConfigurationResponse;
import com.dure.imonitor.mongocharts.service.MongochartsService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping("/v1.0/mongocharts")
public class MongochartsController {

	private static final Logger logger = LogManager.getLogger(MongochartsController.class);

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@Autowired
	MongochartsService mongochartsService;

	@PostMapping("/addMongoChartConfiguration")
	public ResponseDTO<String> addMongoChartConfiguration(
			@RequestBody AddMongoChartConfigurationRequest addMongoChartConfigurationRequest, HttpServletResponse httpServletResponse) {

		logger.info("MongochartsController - Inside addMongoChartConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(mongochartsService.addMongoChartConfiguration(addMongoChartConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_MONGO_CHARTS_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateMongoChartConfiguration")
	public ResponseDTO<String> updateMongoChartConfiguration(
			@RequestBody UpdateMongoChartConfigurationRequest updateMongoChartConfigurationRequest, HttpServletResponse httpServletResponse) {

		logger.info("MongochartsController - Inside updateMongoChartConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(mongochartsService.updateMongoChartConfiguration(updateMongoChartConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_MONGO_CHARTS_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMongochartsConfiguration")
	public ResponseDTO<GetMongochartsConfigurationResponse> getMongochartsConfiguration(@RequestBody GetMongochartsConfigurationRequest getMongochartsConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("MongochartsController - Inside getMongochartsConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetMongochartsConfigurationResponse> responseDTO = new ResponseDTO<GetMongochartsConfigurationResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(mongochartsService.getMongochartsConfiguration(getMongochartsConfigurationRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG__GET_MONGO_CHARTS_CONFIGURATION);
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
