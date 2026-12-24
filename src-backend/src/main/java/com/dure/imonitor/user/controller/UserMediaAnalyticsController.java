package com.dure.imonitor.user.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetClicksCountSummaryRequest;
import com.dure.imonitor.user.request.GetClicksDataSummaryRequest;
import com.dure.imonitor.user.request.UserMediaAnalyticsRequest;
import com.dure.imonitor.user.response.ClicksCountSummaryResponse;
import com.dure.imonitor.user.response.ClicksCountSummaryResponseWrapper;
import com.dure.imonitor.user.response.ClicksDataSummaryResponse;
import com.dure.imonitor.user.response.UserMediaAnalyticsResponse;
import com.dure.imonitor.user.service.UserMediaAnalyticsService;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/user")
public class UserMediaAnalyticsController {

	private static final Logger logger = LogManager.getLogger(UserController.class);
	
	@Autowired
    UserMediaAnalyticsService userMediaAnalyticsService;

	
	@PostMapping("/saveUserDetailsOnClicks")
	public ResponseDTO<UserMediaAnalyticsResponse> saveUserDetailsOnClicks(@Valid
			@RequestBody UserMediaAnalyticsRequest userMediaAnalyticsRequest, HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside saveUserDetailsOnClicks method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<UserMediaAnalyticsResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if ( Objects.nonNull(userMediaAnalyticsRequest)) {
			responseDTO.setData(userMediaAnalyticsService.saveUserDetailsOnClicks(userMediaAnalyticsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SAVE_USER_ON_CLICK);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}



	@PostMapping("/getClickCountSummary")
	public ResponseEntity<ClicksCountSummaryResponseWrapper> getClicksSummary(
	        @Valid @RequestBody @Nullable GetClicksCountSummaryRequest request) {

	    logger.info("UserMediaAnalyticsController - Inside getClicksSummary Method");

	    try {
	        ClicksCountSummaryResponseWrapper responseWrapper = userMediaAnalyticsService.getClicksSummary(request);

	        if (responseWrapper.getClickCountsummaries().isEmpty()) {
	            ClicksCountSummaryResponse emptyResponse = new ClicksCountSummaryResponse();
	            emptyResponse.setMessage("No analytics records found.");
	            responseWrapper.getClickCountsummaries().add(emptyResponse);
	            return ResponseEntity.noContent().build();
	        }

	        for (ClicksCountSummaryResponse clicksSummary : responseWrapper.getClickCountsummaries()) {
	            clicksSummary.setMessage("Clicks summary retrieved successfully.");
	        }

	        return ResponseEntity.ok(responseWrapper);

	    } catch (Exception e) {
	        logger.error("Error occurred while retrieving clicks summary: ", e);
	        ClicksCountSummaryResponse errorResponse = new ClicksCountSummaryResponse();
	        errorResponse.setMessage("Error occurred while retrieving clicks summary.");

	        ClicksCountSummaryResponseWrapper errorResponseWrapper = new ClicksCountSummaryResponseWrapper();
	        errorResponseWrapper.getClickCountsummaries().add(errorResponse);

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseWrapper);
	    }
	}

	
	
	@PostMapping("/getClickDataSummary")
	public ResponseEntity<List<ClicksDataSummaryResponse>> getClicksDataSummary(
	        @Valid @RequestBody GetClicksDataSummaryRequest request) {

	    logger.info("UserMediaAnalyticsController - Inside getClicksSummary Method");

	    try {
	        List<ClicksDataSummaryResponse> clicksSummaryList = userMediaAnalyticsService.getClicksDataSummary(request);

	        if (clicksSummaryList.isEmpty()) {
	            ClicksDataSummaryResponse emptyResponse = new ClicksDataSummaryResponse();
	            emptyResponse.setMessage("No Click records found.");
	            return ResponseEntity.noContent().build();
	        }

	        return ResponseEntity.ok(clicksSummaryList);

	    } catch (Exception e) {
	        logger.error("Error occurred while retrieving clicks summary: ", e);
	        ClicksDataSummaryResponse errorResponse = new ClicksDataSummaryResponse();
	        errorResponse.setMessage("Error occurred while retrieving clicks summary.");

	        List<ClicksDataSummaryResponse> errorList = new ArrayList<>();
	        errorList.add(errorResponse);

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorList);
	    }
	}
	
	
	}









