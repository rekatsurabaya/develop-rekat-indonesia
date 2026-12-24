package com.dure.imonitor.user.controller;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.CommunityAggregationResponse;
import com.dure.imonitor.user.dto.CommunityQuestionAggregationRequest;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.UserMetricsRequest;
import com.dure.imonitor.user.response.UserMetricsResponse;
import com.dure.imonitor.user.service.IntegratedCssService;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping("/v1.0/integratedCSS")
public class IntegratedCssController {
	
	@Autowired
	 private  IntegratedCssService userMetricsService;

	 @PostMapping("/getUserMetrics")
	 public ResponseDTO<UserMetricsResponse> getUserMetrics(
	         @RequestBody UserMetricsRequest request,
	         HttpServletResponse httpServletResponse) {

	     ResponseDTO<UserMetricsResponse> responseDTO = new ResponseDTO<>();
	     int httpStatusCode;

	     responseDTO.setData(userMetricsService.getUserMetrics(request));
	     responseDTO.setMessage("Metrics summary fetched successfully");
	     httpStatusCode = HttpStatus.OK.value();

	     httpServletResponse.setStatus(httpStatusCode);
	     responseDTO.setStatus(httpStatusCode);
	     return responseDTO;
	 }

	 
	 @PostMapping("/responsecases")
	    public CommunityAggregationResponse getResponseCaseCounts(
	            @RequestBody CommunityQuestionAggregationRequest req) {
	        return userMetricsService.aggregateResponseCaseCounts(req);
	    }

}
