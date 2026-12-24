package com.dure.imonitor.opendashboard.controller;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.response.OpenDashboardResponse;
import com.dure.imonitor.opendashboard.service.DashboardChartService;
import com.dure.imonitor.opendashboard.survey.OpenDashboardSurvey;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/opendashboard/")
public class DashboardChartController {

	@Autowired
	private DashboardChartService dashboardChartService;


	private static final Logger logger = LogManager.getLogger(OpenDashboardController.class);

	@PostMapping("/getChartData")
	public ResponseDTO<OpenDashboardResponse> getChartData(
			@RequestBody OpenDashboardRequest openDashboardRequest, HttpServletResponse httpServletResponse) {

		logger.info("DashboardChartController - Inside getChartData method");

		ResponseDTO<OpenDashboardResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;

		try {
			OpenDashboardResponse result = dashboardChartService.getAggregatedQuestionSum(openDashboardRequest);

			responseDTO.setData(result);
			responseDTO.setMessage("User case counts retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();

		} catch (Exception e) {
			logger.error("Error while getting user case counts", e);
			httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
			responseDTO.setMessage("Something went wrong while retrieving case counts");
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

}