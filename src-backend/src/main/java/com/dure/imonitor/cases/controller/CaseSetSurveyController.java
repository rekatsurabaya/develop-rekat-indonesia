package com.dure.imonitor.cases.controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.dto.SurveyBasicDetailsResponseDTO;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.request.AddCaseSetForSurveyWithMultipleSectionsRequest;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.cases.request.AssistedExcelGenerationRequest;
import com.dure.imonitor.cases.request.AssistedUserSurveyCountRequest;
import com.dure.imonitor.cases.request.ChangeCaseStatusForServiceRequest;
import com.dure.imonitor.cases.request.CountOfHealthWorkerIdsBySurveyIdRequest;
import com.dure.imonitor.cases.request.DataAggregationForSurveysRequest;
import com.dure.imonitor.cases.request.DumpATMKneyaNearmeIdDetailsRequest;
import com.dure.imonitor.cases.request.DumpSurveyIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.EditCaseSetSurveyRequest;
import com.dure.imonitor.cases.request.GetAvailabilityofTBDrugsRequest;
import com.dure.imonitor.cases.request.GetCaseSetSurveyByCommunityIdRequest;
import com.dure.imonitor.cases.request.GetCaseSetSurveyByUserIdRequest;
import com.dure.imonitor.cases.request.GetCaseSetSurveyDetailsRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetDashboardStatsForSurveyRequest;
import com.dure.imonitor.cases.request.GetNewIndicatorsForStigmaSurveyRequest;
import com.dure.imonitor.cases.request.GetParentChildQuestionIdsRequest;
import com.dure.imonitor.cases.request.GetSurveyAnalysisByChannelTypeRequest;
import com.dure.imonitor.cases.request.GetSurveyAnalysisByCommunityIdRequest;
import com.dure.imonitor.cases.request.GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetSurveyDashboardUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetSurveyIndicatorDataWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetSurveyIndicatorUNAIDSDataRequest;
import com.dure.imonitor.cases.request.GetSurveyQuestionsDataGenderWiseRequest;
import com.dure.imonitor.cases.request.GetSurveyScoreFlagForCommunityRequest;
import com.dure.imonitor.cases.request.GetTreatmentAdherenceSurveyDataResponseRequest;
import com.dure.imonitor.cases.request.GetTreatmentAdherenceTrendChartDataRequest;
import com.dure.imonitor.cases.request.GetUNAIDSFacilityScoreDataRequest;
import com.dure.imonitor.cases.request.GraphStatsForCaseSetSurveyRequest;
import com.dure.imonitor.cases.request.SurveyAnalyticsDataRequest;
import com.dure.imonitor.cases.request.SurveyBasicDetailsRequest;
import com.dure.imonitor.cases.request.SurveyExcelGenerationRequest;
import com.dure.imonitor.cases.request.SurveyIndicatorDataRequest;
import com.dure.imonitor.cases.request.UpdateSurveyFromDashboardRequest;
import com.dure.imonitor.cases.response.AddCaseSetForSurveyResponse;
import com.dure.imonitor.cases.response.AssistedExcelGenerationResponse;
import com.dure.imonitor.cases.response.AssistedUserSurveyCountResponse;
import com.dure.imonitor.cases.response.CountOfHealthWorkerIdsBySurveyIdResponse;
import com.dure.imonitor.cases.response.GetAvailabilityofTBDrugsResponse;
import com.dure.imonitor.cases.response.GetCaseSetSurveyByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetCaseSetSurveyByUserIdResponse;
import com.dure.imonitor.cases.response.GetCaseSetSurveyDetailsResponse;
import com.dure.imonitor.cases.response.GetDashboardStatsForSurveyResponse;
import com.dure.imonitor.cases.response.GetNewIndicatorsForStigmaSurveyResponse;
import com.dure.imonitor.cases.response.GetParentChildQuestionIdsResponse;
import com.dure.imonitor.cases.response.GetSurveyAnalysisByChannelTypeResponse;
import com.dure.imonitor.cases.response.GetSurveyAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetSurveyIndicatorDataWithGlobalFiltersResponse;
import com.dure.imonitor.cases.response.GetSurveyIndicatorUNAIDSDataResponse;
import com.dure.imonitor.cases.response.GetSurveyQuestionsDataGenderWiseResponse;
import com.dure.imonitor.cases.response.GetTreatmentAdherenceSurveyDataResponse;
import com.dure.imonitor.cases.response.GetTreatmentAdherenceTrendChartDataResponse;
import com.dure.imonitor.cases.response.GetUNAIDSFacilityScoreDataResponse;
import com.dure.imonitor.cases.response.GraphStatsForCaseSetSurveyResponse;
import com.dure.imonitor.cases.response.IndicatorResponse;
import com.dure.imonitor.cases.response.SurveyAnalyticsDataResponse;
import com.dure.imonitor.cases.response.SurveyExcelGenerationResponse;
import com.dure.imonitor.cases.response.SurveyGroupedResponse;
import com.dure.imonitor.cases.response.SurveyIndicatorDataResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getconnected.request.GetIconByCommunityIdRequest;
import com.dure.imonitor.user.dto.UserDTO;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;

@RestController
@RequestMapping("/v1.0/caseSetSurvey")
public class CaseSetSurveyController {

	private static final Logger logger = LogManager.getLogger(CaseSetSurveyController.class);

	@Autowired
	CaseSetSurveyService caseSetSurveyService;

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@PostMapping("/addCaseSetForSurvey")
	public ResponseDTO<AddCaseSetForSurveyResponse> addCaseSetForSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody AddCaseSetSurveyRequest addCaseSetSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside addCaseSetForSurvey method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<AddCaseSetForSurveyResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.addCaseSetForSurvey(addCaseSetSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addCaseSetForSurveyWithMultipleSections")
	public ResponseDTO<String> addCaseSetForSurveyWithMultipleSections(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody AddCaseSetForSurveyWithMultipleSectionsRequest addCaseSetForSurveyWithMultipleSectionsRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside addCaseSetForSurvey method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.addCaseSetForSurveyWithMultipleSections(addCaseSetForSurveyWithMultipleSectionsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCaseSetForSurveyByCommunityId")
	public ResponseDTO<List<GetCaseSetSurveyByCommunityIdResponse>> getCaseSetForSurveyByCommunityId(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody GetCaseSetSurveyByCommunityIdRequest getCaseSetSurveyByCommunityIdRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getCaseSetForSurveyByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetCaseSetSurveyByCommunityIdResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					caseSetSurveyService.getCaseSetForSurveyByCommunityId(getCaseSetSurveyByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCaseSetForSurveyByUserId")
	public ResponseDTO<List<GetCaseSetSurveyByUserIdResponse>> getCaseSetForSurveyByUserId(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody GetCaseSetSurveyByUserIdRequest getCaseSetSurveyByUserIdRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getCaseSetForSurveyByUserId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetCaseSetSurveyByUserIdResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO
					.setData(caseSetSurveyService.getCaseSetForSurveyByUserId(getCaseSetSurveyByUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_USER_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCaseSetSurveyDetails")
	public ResponseDTO<GetCaseSetSurveyDetailsResponse> getCaseSetSurveyDetails(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody GetCaseSetSurveyDetailsRequest getCaseSetSurveyDetailsRequest,	HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getCaseSetSurveyDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetCaseSetSurveyDetailsResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getCaseSetSurveyDetails(getCaseSetSurveyDetailsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getDashboardStats")
	public ResponseDTO<GetDashboardStatsForSurveyResponse> getDashboardStats(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetDashboardStatsForSurveyRequest getDashboardStatsForSurveyRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getDashboardStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetDashboardStatsForSurveyResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					caseSetSurveyService.getDashboardStats(getDashboardStatsForSurveyRequest,
							userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_DASHBOARD_STATS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getGraphStats")
	public ResponseDTO<List<GraphStatsForCaseSetSurveyResponse>> getGraphStats(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GraphStatsForCaseSetSurveyRequest graphStatsForCaseSetSurveyRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getGraphStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GraphStatsForCaseSetSurveyResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					caseSetSurveyService.getGraphStats(graphStatsForCaseSetSurveyRequest,
							userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_GRAPH_STATS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getSurveyInfoForDashboardUsingCommunityId")
	public ResponseDTO<List<GetSurveyDashboardUsingCommunityIdRequest>> getSurveyInfoForDashboardUsingCommunityId(@RequestBody GetSurveyDashboardUsingCommunityIdRequest surveyRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceInfoForDashboardUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetSurveyDashboardUsingCommunityIdRequest>> responseDTO = new ResponseDTO<List<GetSurveyDashboardUsingCommunityIdRequest>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getSurveyDashboardUsingCommunityId(surveyRequest.getCommunityId(),userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	
	@PostMapping("/getDashboardChartInfoUsingCommunityId")
	public ResponseDTO<JSONArray> getSurveyInfoForDashboardUsingCommunityId(@RequestBody GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getDashboardChartInfoUsingCommunityId(getDashboardChartInfoUsingCommunityIdRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_COMMUNITY_ID);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/getDashboardChartInfoUsingCommunity")
	public ResponseDTO<List<IndicatorResponse>> getSurveyInfoForDashboardUsingCommunity(@RequestBody GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<IndicatorResponse>> responseDTO = new ResponseDTO<List<IndicatorResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getDashboardChartInfoUsingCommunity(getDashboardChartInfoUsingCommunityIdRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_COMMUNITY_ID);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/getSurveyAnalysisByCommunityId")
	public ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>> getSurveyAnalysisByCommunityId(@RequestBody GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSurveyAnalysisByCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getSurveyAnalysisByCommunityId(getSurveyAnalysisByCommunityIdRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/getSurveyAnalysisByChannelType")
	public ResponseDTO<GetSurveyAnalysisByChannelTypeResponse> getSurveyAnalysisByChannelType(@RequestBody GetSurveyAnalysisByChannelTypeRequest getSurveyAnalysisByChannelTypeRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSurveyAnalysisByChannelType method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetSurveyAnalysisByChannelTypeResponse> responseDTO = new ResponseDTO<GetSurveyAnalysisByChannelTypeResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getSurveyAnalysisByChannelType(getSurveyAnalysisByChannelTypeRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/getDashboardChartInfoUsingCommunityIdWithGlobalFilters")
	public ResponseDTO<JSONArray> getSurveyInfoForDashboardUsingCommunityIdWithGlobalFilters(@RequestBody GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSurveyInfoForDashboardUsingCommunityIdWithGlobalFilters method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getDashboardChartInfoUsingCommunityIdWithGlobalFilters(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_BY_COMMUNITY_ID);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/getSurveyAnalysisByCommunityIdWithGlobalFilters")
	public ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>> getSurveyAnalysisByCommunityIdWithGlobalFilters(@RequestBody GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSurveyAnalysisByCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetSurveyAnalysisByCommunityIdResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getSurveyAnalysisByCommunityIdWithGlobalFilters(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping(value="/bulkCasesRaises", consumes = {"multipart/form-data"})
	public ResponseDTO<String> bulkCasesRaises(@RequestParam MultipartFile file,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	@RequestParam String questionIds,
																	@RequestParam String questionDependentQuestionFlag,
																	@RequestParam Long surveyId,
																	@RequestParam Long sectionId,
																	@RequestParam Boolean healthWorkerFlag, 
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetSurveyController - Inside Upload Excel For Case Raise method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.bulkCasesRaises(communityId,languageId, file,questionIds,questionDependentQuestionFlag,surveyId,sectionId,healthWorkerFlag, userDTO));
			responseDTO.setMessage("Data Upload Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyScoreFlagForCommunity")
	public ResponseDTO<Boolean> getSurveyScoreFlagForCommunity(@RequestBody GetSurveyScoreFlagForCommunityRequest getSurveyScoreFlagForCommunityRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSurveyScoreFlagForCommunity method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Boolean> responseDTO = new ResponseDTO<Boolean>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.getSurveyScoreFlagForCommunitys(getSurveyScoreFlagForCommunityRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	@PostMapping("/surveyExcelGeneration")
	public ResponseDTO<SurveyExcelGenerationResponse> surveyExcelGeneration(@RequestBody SurveyExcelGenerationRequest surveyExcelGenerationRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside surveyExcelGeneration method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<SurveyExcelGenerationResponse> responseDTO = new ResponseDTO<SurveyExcelGenerationResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.surveyExcelGeneration(surveyExcelGenerationRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	//@Scheduled(cron = "0 0 0/1 * * *")
	public void removeFromCache() {
		caseSetSurveyService.removeDataFromCache();
	}
	
	@PostMapping("/removeSurveyCache")
	public ResponseDTO<String> removeSurveyCache(HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside removeSurveyCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					//responseDTO.setData(caseSetSurveyService.removeSurveyCache());
					responseDTO.setMessage("Survey Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	
	@GetMapping("/ageUpdate")
	public List<Long> updateAgeList() 
	{
		 return caseSetSurveyService.updateAgeService();
	}
	
	
	@PostMapping("/dumpSurveyIndicatorDataUsingCommunityId")
	public ResponseDTO<String> dumpSurveyIndicatorDataUsingCommunityId(@RequestBody DumpSurveyIndicatorDataUsingCommunityIdRequest dumpSurveyIndicatorDataUsingCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside removeServiceCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService.dumpSurveyIndicatorDataUsingCommunityId(dumpSurveyIndicatorDataUsingCommunityIdRequest,userDTO));
					responseDTO.setMessage("Service Indicator Data Migrated..!");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSurveyIndicatorData")
	public ResponseDTO<SurveyIndicatorDataResponse> getSurveyIndicatorData(@RequestBody SurveyIndicatorDataRequest surveyIndicatorDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceIndicatorData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<SurveyIndicatorDataResponse> responseDTO = new ResponseDTO<SurveyIndicatorDataResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService.getSurveyIndicatorData(surveyIndicatorDataRequest,userDTO));
					responseDTO.setMessage(DashboardMessages.MSG_SURVEY_INDICATOR_DATA);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/addCaseSetForSurveyMUltipleSections")
	public ResponseDTO<String> addCaseSetForSurveyMUltipleSections(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody List<AddCaseSetSurveyRequest> addCaseSetSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside addCaseSetForSurvey method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.addCaseSetForSurveyMUltipleSections(addCaseSetSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping(value="/bulkSurveyUNAIDS", consumes = {"multipart/form-data"})
	public ResponseDTO<String> bulkSurveyUNAIDS(@RequestParam MultipartFile file,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	@RequestParam Long surveyId,
																	@RequestParam Long sectionId,
																	@RequestParam Boolean healthWorkerFlag,
																	@RequestParam Long healthWorkerId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetSurveyController - Inside bulkSurveyUNAIDSe method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.bulkSurveyUNAIDS(communityId,languageId, file,surveyId,sectionId,
					healthWorkerFlag,healthWorkerId,userDTO));
			responseDTO.setMessage("Data Upload Successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getSurveyAnalyticsData")
	public ResponseDTO<SurveyAnalyticsDataResponse> getSurveyAnalyticsData(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody SurveyAnalyticsDataRequest surveyAnalyticsDataRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<SurveyAnalyticsDataResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getSurveyAnalyticsData(surveyAnalyticsDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/editCaseSetForSurvey")
	public ResponseDTO<String> editCaseSetForSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody EditCaseSetSurveyRequest addCaseSetSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside addCaseSetForSurvey method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.editCaseSetForSurvey(addCaseSetSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyIndicatorUNAIDSData")
	public ResponseDTO<GetSurveyIndicatorUNAIDSDataResponse> getSurveyIndicatorUNAIDSData(
			@RequestBody GetSurveyIndicatorUNAIDSDataRequest getSurveyIndicatorUNAIDSDataRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetSurveyIndicatorUNAIDSDataResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getSurveyIndicatorUNAIDSData(getSurveyIndicatorUNAIDSDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getUNAIDSFacilityScoreData")
	public ResponseDTO<GetUNAIDSFacilityScoreDataResponse> getUNAIDSFacilityScoreData(
			@RequestBody GetUNAIDSFacilityScoreDataRequest getUNAIDSFacilityScoreDataRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getUNAIDSFacilityScoreData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetUNAIDSFacilityScoreDataResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getUNAIDSFacilityScoreData(getUNAIDSFacilityScoreDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/dataAggerationForSurveys")
	public ResponseDTO<String> dataAggerationForSurveys(@RequestBody DataAggregationForSurveysRequest dataAggregationForSurveysRequest,
			HttpServletResponse httpServletResponse) {

		logger.info(" CaseSetSurveyController- Inside dataAggerationForSurveys method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.dataAggerationForSurveys(dataAggregationForSurveysRequest,userDTO));
			responseDTO.setMessage("Cases Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping(value="/surveyUploadExcel", consumes = {"multipart/form-data"})
	public ResponseDTO<Map<String,String>> surveyUploadExcel(
																	@RequestParam MultipartFile bulkUploadExcelFile,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetSurveyController - Inside Excel For Bulk Upload method");

		ResponseDTO<Map<String,String>> responseDTO = new ResponseDTO<Map<String,String>>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.surveyUploadExcel(communityId,languageId, bulkUploadExcelFile, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DOWNLOAD_EXCEL_DATA_FOR_BULK_UPLOAD);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getSurveyQuestionsDataGenderWise")
	public ResponseDTO<GetSurveyQuestionsDataGenderWiseResponse> getSurveyQuestionsDataGenderWise(
			@RequestBody GetSurveyQuestionsDataGenderWiseRequest getSurveyQuestionsDataGenderWiseRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getUNAIDSFacilityScoreData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetSurveyQuestionsDataGenderWiseResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getSurveyQuestionsDataGenderWise(getSurveyQuestionsDataGenderWiseRequest, userDTO));
			responseDTO.setMessage("Data retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getSurveyIndicatorDataWithGlobalFilters")
	public ResponseDTO<GetSurveyIndicatorDataWithGlobalFiltersResponse> getSurveyIndicatorDataWithGlobalFilters(@RequestBody GetSurveyIndicatorDataWithGlobalFiltersRequest getSurveyIndicatorDataWithGlobalFiltersRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyIndicatorDataWithGlobalFilters method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetSurveyIndicatorDataWithGlobalFiltersResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getSurveyIndicatorDataWithGlobalFilters(getSurveyIndicatorDataWithGlobalFiltersRequest,userDTO));
			responseDTO.setMessage("Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getTreatmentAdherenceSurveyData") // specific for CIHR
	public ResponseDTO<List<GetTreatmentAdherenceSurveyDataResponse>> getTreatmentAdherenceSurveyData(@RequestBody GetTreatmentAdherenceSurveyDataResponseRequest getTreatmentAdherenceSurveyDataResponseRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getTreatmentAdherenceSurveyData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<List<GetTreatmentAdherenceSurveyDataResponse>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getTreatmentAdherenceSurveyData(getTreatmentAdherenceSurveyDataResponseRequest,userDTO));
			responseDTO.setMessage("Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getTreatmentAdherenceTrendChartData") // specific for CIHR
	public ResponseDTO<GetTreatmentAdherenceTrendChartDataResponse> getTreatmentAdherenceTrendChartData(
			@RequestBody GetTreatmentAdherenceTrendChartDataRequest getTreatmentAdherenceTrendChartDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getTreatmentAdherenceTrendChartData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetTreatmentAdherenceTrendChartDataResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService
					.getTreatmentAdherenceTrendChartData(getTreatmentAdherenceTrendChartDataRequest, userDTO));
			responseDTO.setMessage("Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getParentChildQuestionIds")
	public ResponseDTO<GetParentChildQuestionIdsResponse> getParentChildQuestionIds(
			@RequestBody GetParentChildQuestionIdsRequest getParentChildQuestionIdsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getParentChildQuestionIds method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetParentChildQuestionIdsResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			if(getParentChildQuestionIdsRequest.getGetSectionWise()) {
				responseDTO.setData(caseSetSurveyService
					.getParentChildQuestionIdsSectionWise(getParentChildQuestionIdsRequest, userDTO));
			}else
			{
				responseDTO.setData(caseSetSurveyService
						.getParentChildQuestionIds(getParentChildQuestionIdsRequest, userDTO));
			}
			responseDTO.setMessage("Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/dumpATMKneyaNearmeIdDetails")
	public ResponseDTO<String> dumpATMKneyaNearmeIdDetails(
			@RequestBody DumpATMKneyaNearmeIdDetailsRequest dumpATMKneyaNearmeIdDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside dumpATMKneyaNearmeIdDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService
					.dumpATMKneyaNearmeIdDetails(dumpATMKneyaNearmeIdDetailsRequest, userDTO));
			responseDTO.setMessage("Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/assistedUserSurveyCount")
	public ResponseDTO<Collection<AssistedUserSurveyCountResponse>> assistedUserRaisedSurveyCount(@RequestBody @Valid AssistedUserSurveyCountRequest assistedUserSurveyCountRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Collection<AssistedUserSurveyCountResponse>> responseDTO = new ResponseDTO<Collection<AssistedUserSurveyCountResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService.assistedUserRaisedSurveyCount(assistedUserSurveyCountRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_REPORTSCOUNT);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	
	@PostMapping("assistedUserExcelGeneration")
	public ResponseDTO<AssistedExcelGenerationResponse> assistedUserSurveyExcelGeneration(@RequestBody AssistedExcelGenerationRequest assistedExcelGenerationRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside assistedUserSurveyExcelGeneration method");

		ResponseDTO<AssistedExcelGenerationResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			String contextPath=request.getSession().getServletContext().getRealPath("/");
			responseDTO.setData(caseSetSurveyService.assistedUserSurveyExcelGeneration(assistedExcelGenerationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.REPORT_GENERATION_SUCCESS);
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("updateSurveyFromDashboard")
	public ResponseDTO<String> updateSurveyFromDashboard(@RequestBody UpdateSurveyFromDashboardRequest updateSurveyFromDashboardRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside updateSurveyFromDashboard method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.updateSurveyFromDashboard(updateSurveyFromDashboardRequest, userDTO));
			responseDTO.setMessage("Survey update from Dashboard");
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("countOfHealthWorkerIdsBySurveyId")
	public ResponseDTO<CountOfHealthWorkerIdsBySurveyIdResponse> countOfHealthWorkerIdsBySurveyId(@RequestBody CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside countOfHealthWorkerIdsBySurveyId method");

		ResponseDTO<CountOfHealthWorkerIdsBySurveyIdResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.countOfHealthWorkerIdsBySurveyId(countOfHealthWorkerIdsBySurveyIdRequest, userDTO));
			responseDTO.setMessage("Survey update from Dashboard");
			httpStatusCode = HttpStatus.OK.value();
 
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/syncSurveyExcelGeneration")
	public ResponseDTO<String> syncSurveyExcelGeneration(@RequestBody GetIconByCommunityIdRequest communityId,HttpServletResponse httpServletResponse) throws JsonProcessingException {

		logger.info("CommunityController - Inside syncSurveyExcelGeneration method");
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService.syncSurveyExcelGeneration(communityId.getCommunityId(),communityId.getHardReload(),communityId.getRoleId(),communityId.getSurveyId())) ;
					responseDTO.setMessage("Survey Excel Sync Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/updateSurveyExcelGeneration")
	public ResponseDTO<SurveyExcelGenerationResponse> updateSurveyExcelGeneration(@RequestBody SurveyExcelGenerationRequest surveyExcelGenerationRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside surveyExcelGeneration method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<SurveyExcelGenerationResponse> responseDTO = new ResponseDTO<SurveyExcelGenerationResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.updateSurveyExcelGeneration(surveyExcelGenerationRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	
	@PostMapping("/globalSurveyCounters")
	public ResponseDTO<Map<String, Long>> globalSurveyCounters(
			@RequestBody CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside globalSurveyCounters method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String, Long>> responseDTO = new ResponseDTO<Map<String, Long>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetSurveyService.globalSurveyCounters(countOfHealthWorkerIdsBySurveyIdRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }


	//new API for Survey Excel

	@PostMapping("/getAvailabilityofTBDrugs")
	public ResponseDTO<GetAvailabilityofTBDrugsResponse> getAvailabilityofTBDrugs(
			@RequestBody GetAvailabilityofTBDrugsRequest getAvailabilityofTBDrugsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getAvailabilityofTBDrugs method");

		UserDTO userDTO = new UserDTO();
		ResponseDTO<GetAvailabilityofTBDrugsResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getAvailabilityofTBDrugs(getAvailabilityofTBDrugsRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_DASHBOARD_STATS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	//new indicaotr option count 
	@PostMapping("/getNewIndicatorsForStigmaSurvey")
	public ResponseDTO<GetNewIndicatorsForStigmaSurveyResponse> getNewIndicatorsForStigmaSurvey(
			@RequestBody GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getAvailabilityofTBDrugs method");

		UserDTO userDTO = new UserDTO();
		ResponseDTO<GetNewIndicatorsForStigmaSurveyResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetSurveyService.getNewIndicatorsForStigmaSurvey(getNewIndicatorsForStigmaSurveyRequest,userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_DASHBOARD_STATS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	//new indicaotr option count 
		@PostMapping("/getNewIndicatorsForChildHoodTBSurvey")
		public ResponseDTO<GetNewIndicatorsForStigmaSurveyResponse> getIndicatorsCountForChildHoodTBSurvey(
				@RequestBody GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("CaseSetSurveyController - Inside getAvailabilityofTBDrugs method");

			UserDTO userDTO = new UserDTO();
			ResponseDTO<GetNewIndicatorsForStigmaSurveyResponse> responseDTO = new ResponseDTO();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(caseSetSurveyService.getIndicatorsCountForChildHoodTBSurvey(getNewIndicatorsForStigmaSurveyRequest,userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_DASHBOARD_STATS);
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}

		
		  @PostMapping("/getSurveyBasicDetails")
		    public ResponseDTO<List<SurveyBasicDetailsResponseDTO>> getSurveyBasicDetails(
		    		@RequestBody SurveyBasicDetailsRequest surveyBasicDetailsRequest,
		            HttpServletResponse httpServletResponse) {
		        logger.info("SurveyBasicDetailsController - Inside getSurveyBasicDetails method");

		        ResponseDTO<List<SurveyBasicDetailsResponseDTO>> responseDTO = new ResponseDTO<>();
		        int httpStatusCode;

		        if (Objects.nonNull(surveyBasicDetailsRequest.getSurveyId())) {
		            List<SurveyBasicDetailsResponseDTO> result = caseSetSurveyService.getSurveyBasicDetails(surveyBasicDetailsRequest);
		            responseDTO.setData(result);
		            responseDTO.setMessage("Survey basic details fetched successfully");
		            httpStatusCode = HttpStatus.OK.value();
		        } else {
		            httpStatusCode = HttpStatus.BAD_REQUEST.value();
		            responseDTO.setMessage("Survey ID must not be null");
		        }

		        httpServletResponse.setStatus(httpStatusCode);
		        responseDTO.setStatus(httpStatusCode);

		        return responseDTO;
		    }
		  
		  
			@PostMapping("/getHospitalSelected")
			public ResponseDTO<List<String>> getHospitalSelected(// @RequestHeader(value = "accessToken") String accessToken,
					@RequestBody SurveyAnalyticsDataRequest getHospitalSelected, HttpServletResponse httpServletResponse) {

				logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<List<String>> responseDTO = new ResponseDTO();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
				responseDTO.setData(caseSetSurveyService.getHospitalSelected(getHospitalSelected, userDTO));
					responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
			}
		
			
			@PostMapping("/getGroupedSurveyDataWithStatus")
			public ResponseDTO<SurveyGroupedResponse> getGroupedSurveyDataWithStatus(// @RequestHeader(value = "accessToken") String accessToken,
					@RequestBody SurveyAnalyticsDataRequest surveyAnalyticsDataRequest, HttpServletResponse httpServletResponse) {

				logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<SurveyGroupedResponse> responseDTO = new ResponseDTO();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService.getGroupedSurveyDataWithStatus(surveyAnalyticsDataRequest));
					responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
			}
			
			
			
			@PostMapping("/getCaseListbyCaseId")
			public ResponseDTO<List<CaseSetSurvey>> getCaseSetSurveyById(
					@RequestBody ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest,
					HttpServletResponse httpServletResponse) {

				logger.info("CaseSetController - Inside updateCaseStatusForService method");
				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<List<CaseSetSurvey>> responseDTO = new ResponseDTO<List<CaseSetSurvey>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService
							.getCaseListbyCaseId(changeCaseStatusForServiceRequest.getCaseSetId()));
					responseDTO.setMessage(AppMessages.MSG_CHANGED_CASE_STATUS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
			}
			
			
			@PostMapping("/changeCaseStatusForSurvey")
			public ResponseDTO<String> changeCaseStatusForService(
					@RequestBody ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest,
					HttpServletResponse httpServletResponse) {

				logger.info("CaseSetController - Inside updateCaseStatusForService method");
				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetSurveyService
							.changeCaseStatusForService(changeCaseStatusForServiceRequest, userDTO));
					responseDTO.setMessage(AppMessages.MSG_CHANGED_CASE_STATUS);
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
