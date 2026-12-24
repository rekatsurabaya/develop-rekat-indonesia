package com.dure.imonitor.dynamicdashboard.controller;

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

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.dynamicdashboard.dto.PageSetupDetailsDTO;
import com.dure.imonitor.dynamicdashboard.request.AddChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.request.AddChartRequest;
import com.dure.imonitor.dynamicdashboard.request.AddComponentRequest;
import com.dure.imonitor.dynamicdashboard.request.AddOperationsRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateSectionRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateSubSectionRequest;
import com.dure.imonitor.dynamicdashboard.request.ConfigPageRequest;
import com.dure.imonitor.dynamicdashboard.request.GetChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.request.GetConfiguredPageDetailsRequest;
import com.dure.imonitor.dynamicdashboard.request.GetDashboardTemplateByCommunityIdRequest;
import com.dure.imonitor.dynamicdashboard.request.GetServiceCountAnanlysisRequest;
import com.dure.imonitor.dynamicdashboard.request.GetTemplateSectionByTemplateIdRequest;
import com.dure.imonitor.dynamicdashboard.request.GetTemplateSubSectionByTemplateSectionIdRequest;
import com.dure.imonitor.dynamicdashboard.request.LinkTemplateToCommunityRequest;
import com.dure.imonitor.dynamicdashboard.response.GetChartConfigResponse;
import com.dure.imonitor.dynamicdashboard.response.GetDashboardTemplateByCommunityIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetDashboardTemplateResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterChartResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterComponentResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterOperationsResponse;
import com.dure.imonitor.dynamicdashboard.response.GetPageSetupDetailsByComponentIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetServiceCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisRequest;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSectionByTemplateIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSectionDetailsByTemplateIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSubSectionByTemplateSectionIdResponse;
import com.dure.imonitor.dynamicdashboard.service.DynamicDashboardService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/dynamicDashboard")
public class DynamicDashboardController {

	private static final Logger logger = LogManager.getLogger(DynamicDashboardController.class);

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@Autowired
	private DynamicDashboardService dynamicDashboardService;

	@PostMapping("/addDashboardTemplate")
	public ResponseDTO<String> addDashboardTemplate(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddTemplateRequest addTemplateRequest, HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addDashboardTemplate method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addDashboardTemplate(addTemplateRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_DASHBOARD_TEMPLATE_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addChart")
	public ResponseDTO<String> addChart(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddChartRequest addChartRequest, HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addChart method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addChart(addChartRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_CHART_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addComponent")
	public ResponseDTO<String> addComponent(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddComponentRequest addComponentRequest, HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addComponent method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addComponent(addComponentRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_COMPONENT_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addOperations")
	public ResponseDTO<String> addOperations(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddOperationsRequest addOperationsRequest, HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addOperations method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addOperations(addOperationsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_OPERATIONS_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/linkTemplateToCommunity")
	public ResponseDTO<String> linkTemplateToCommunity(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid LinkTemplateToCommunityRequest linkTemplateToCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside linkTemplateToCommunity method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.linkTemplateToCommunity(linkTemplateToCommunityRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_TEMPLATE_LINKED_TO_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addTemplateSection")
	public ResponseDTO<String> addTemplateSection(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddTemplateSectionRequest addTemplateSectionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addTemplateSection method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addTemplateSection(addTemplateSectionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_TEMPLATE_SECTION_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addTemplateSubSection")
	public ResponseDTO<String> addTemplateSubSection(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddTemplateSubSectionRequest addTemplateSubSectionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addTemplateSubSection method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addTemplateSubSection(addTemplateSubSectionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_TEMPLATE_SUB_SECTION_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addChartConfig")
	public ResponseDTO<String> addChartConfig(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddChartConfigRequest addChartConfigRequest, HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside addChartConfig method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.addChartConfig(addChartConfigRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_CHART_CONFIG_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterChartList")
	public ResponseDTO<List<GetMasterChartResponse>> getMasterChartList( // @RequestHeader(value = "accessToken") String
																			// accessToken,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getMasterChartList method");

		ResponseDTO<List<GetMasterChartResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getMasterChartList(userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_MASTER_CHART_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterComponentList")
	public ResponseDTO<List<GetMasterComponentResponse>> getMasterComponentList( // @RequestHeader(value =
																					// "accessToken") String
			// accessToken,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getMasterComponentList method");

		ResponseDTO<List<GetMasterComponentResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getMasterComponentList(userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_MASTER_COMPONENT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterOperationsList")
	public ResponseDTO<List<GetMasterOperationsResponse>> getMasterOperationsList( // @RequestHeader(value =
																					// "accessToken") String
			// accessToken,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getMasterOperationsList method");

		ResponseDTO<List<GetMasterOperationsResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getMasterOperationsList(userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_MASTER_OPERATIONS_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getDashboardTemplateList")
	public ResponseDTO<List<GetDashboardTemplateResponse>> getDashboardTemplateList( // @RequestHeader(value = "accessToken") String
																	// accessToken,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getDashboardTemplateList method");

		ResponseDTO<List<GetDashboardTemplateResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getDashboardTemplateList(userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_DASHBOARD_TEMPLATE_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getDashboardTemplateByCommunityId")
	public ResponseDTO<List<GetDashboardTemplateByCommunityIdResponse>> getDashboardTemplateByCommunityId( // @RequestHeader(value =
																							// "accessToken") String
			// accessToken,
			@RequestBody @Valid GetDashboardTemplateByCommunityIdRequest getDashboardTemplateByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getDashboardTemplateByCommunityId method");

		ResponseDTO<List<GetDashboardTemplateByCommunityIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getDashboardTemplateByCommunityId(getDashboardTemplateByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_DASHBOARD_TEMPLATE_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getTemplateSectionByTemplateId")
	public ResponseDTO<List<GetTemplateSectionByTemplateIdResponse>> getTemplateSectionByTemplateId( // @RequestHeader(value
																										// =
			// "accessToken") String
			// accessToken,
			@RequestBody @Valid GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getTemplateSectionByTemplateId method");

		ResponseDTO<List<GetTemplateSectionByTemplateIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					dynamicDashboardService.getTemplateSectionByTemplateId(getTemplateSectionByTemplateIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_TEMPLATE_SECTION_BY_TEMPLATE_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getTemplateSectionDetailsByTemplateId")
	public ResponseDTO<List<GetTemplateSectionDetailsByTemplateIdResponse>> getTemplateSectionDetailsByTemplateId( // @RequestHeader(value
																										// =
			// "accessToken") String
			// accessToken,
			@RequestBody @Valid GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getTemplateSectionDetailsByTemplateId method");

		ResponseDTO<List<GetTemplateSectionDetailsByTemplateIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					dynamicDashboardService.getTemplateSectionDetailsByTemplateId(getTemplateSectionByTemplateIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_TEMPLATE_SECTION_DETAILS_BY_TEMPLATE_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getTemplateSubSectionByTemplateSectionId")
	public ResponseDTO<List<GetTemplateSubSectionByTemplateSectionIdResponse>> getTemplateSubSectionByTemplateSectionId( // @RequestHeader(value
																															// =
			// "accessToken") String
			// accessToken,
			@RequestBody @Valid GetTemplateSubSectionByTemplateSectionIdRequest getTemplateSubSectionByTemplateSectionIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getTemplateSubSectionByTemplateSectionId method");

		ResponseDTO<List<GetTemplateSubSectionByTemplateSectionIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getTemplateSubSectionByTemplateSectionId(
					getTemplateSubSectionByTemplateSectionIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_TEMPLATE_SUB_SECTION_BY_TEMPLATE_SECTION_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getChartConfigDetails")
	public ResponseDTO<List<GetChartConfigResponse>> getChartConfigDetails( // @RequestHeader(value
																															// =
			// "accessToken") String
			// accessToken,
			@RequestBody @Valid GetChartConfigRequest getChartConfigRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getChartConfigDetails method");

		ResponseDTO<List<GetChartConfigResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getChartConfigDetails(getChartConfigRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CHART_CONFIG_DETAILS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/configurePage")
	public ResponseDTO<String> configurePage(
			@RequestBody @Valid ConfigPageRequest configPageRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside configurePage method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.configurePage(configPageRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_PAGE_CONFIGURED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/getConfiguredPageDetails")
	public ResponseDTO<PageSetupDetailsDTO> getConfiguredPageDetails(
			@RequestBody @Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getConfiguredPageDetails method");

		ResponseDTO<PageSetupDetailsDTO> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getConfiguredPageDetails(getConfiguredPageDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_PAGE_CONFIGURED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/getPageSetupDetailsByComponentId")
	public ResponseDTO<GetPageSetupDetailsByComponentIdResponse> getPageSetupDetailsByComponentId(
			@RequestBody @Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getPageSetupDetailsByComponentId method");

		ResponseDTO<GetPageSetupDetailsByComponentIdResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getPageSetupDetailsByComponentId(getConfiguredPageDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_PAGE_CONFIGURED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/getSurveyCountAnanlysis")
	public ResponseDTO<GetSurveyCountAnanlysisResponse> getSurveyCountAnanlysis(
			@RequestBody @Valid GetSurveyCountAnanlysisRequest getSurveyCountAnanlysisRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getSurveyCountAnanlysis method");

		ResponseDTO<GetSurveyCountAnanlysisResponse> responseDTO = new ResponseDTO<GetSurveyCountAnanlysisResponse>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getSurveyCountAnanlysis(getSurveyCountAnanlysisRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SURVEY_ANALYSIS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	
	@PostMapping("/getServiceCountAnanlysis")
	public ResponseDTO<GetServiceCountAnanlysisResponse> getServiceCountAnanlysis(
			@RequestBody @Valid GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("DynamicDashboardController - Inside getServiceCountAnanlysis method");

		ResponseDTO<GetServiceCountAnanlysisResponse> responseDTO = new ResponseDTO<GetServiceCountAnanlysisResponse>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(dynamicDashboardService.getServiceCountAnanlysis(getServiceCountAnanlysisRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SURVEY_ANALYSIS);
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