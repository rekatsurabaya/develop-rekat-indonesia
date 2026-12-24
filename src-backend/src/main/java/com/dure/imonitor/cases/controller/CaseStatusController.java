package com.dure.imonitor.cases.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.request.AddWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.GetCaseStatusForCommunityRequest;
import com.dure.imonitor.cases.request.GetWorkflowCommunityCaseStatusRequest;
import com.dure.imonitor.cases.request.LinkCaseStatusToCommunityRequest;
import com.dure.imonitor.cases.response.GetCaseStatusForCommunityResponse;
import com.dure.imonitor.cases.response.GetWorkflowCommunityCaseStatusResponse;
import com.dure.imonitor.cases.service.CaseStatusService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/caseStatus")
public class CaseStatusController {

	private static final Logger logger = LogManager.getLogger(CaseStatusController.class);

	@Autowired
	CaseStatusService caseStatusService;

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@PostMapping("/linkCaseStatusToCommunity")
	public ResponseDTO<String> linkCaseStatusToCommunity(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody LinkCaseStatusToCommunityRequest linkCaseStatusToCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseStatusController - Inside linkCaseStatusToCommunity method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseStatusService.linkCaseStatusToCommunity(linkCaseStatusToCommunityRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_CASE_STATUS_LINKED_TO_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addWorkflowCommunityCaseStatus")
	public ResponseDTO<String> addWorkflowCommunityCaseStatus(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody AddWorkflowCommunityCaseStatusRequest addWorkflowCommunityCaseStatusRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseStatusController - Inside addWorkflowCommunityCaseStatus method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseStatusService.addWorkflowCommunityCaseStatus(addWorkflowCommunityCaseStatusRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_WORKFLOW_COMMUNITY_CASESTATUS_ADDED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCaseStatusForCommunity")
	public ResponseDTO<List<GetCaseStatusForCommunityResponse>> getCaseStatusForCommunity(// @RequestHeader(value =
																							// "accessToken") String
																							// accessToken,
			@RequestBody GetCaseStatusForCommunityRequest getCaseStatusForCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseStatusController - Inside getCaseStatusForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetCaseStatusForCommunityResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseStatusService.getCaseStatusForCommunity(getCaseStatusForCommunityRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_CASE_STATUS_FOR_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getWorkflowCommunityCaseStatus")
	public ResponseDTO<GetWorkflowCommunityCaseStatusResponse> getWorkflowCommunityCaseStatus(// @RequestHeader(value =
																							// "accessToken") String
																							// accessToken,
			@RequestBody GetWorkflowCommunityCaseStatusRequest getWorkflowCommunityCaseStatusRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseStatusController - Inside getCaseStatusForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetWorkflowCommunityCaseStatusResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseStatusService.getWorkflowCommunityCaseStatus(getWorkflowCommunityCaseStatusRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_WORKFLOW_COMMUNITY_CASESTATUS);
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
