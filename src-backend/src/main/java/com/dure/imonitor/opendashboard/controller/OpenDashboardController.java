package com.dure.imonitor.opendashboard.controller;

import java.text.ParseException;
import java.util.List;
import java.util.Map;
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
import com.dure.imonitor.opendashboard.model.SubCountyOptionResponse;
import com.dure.imonitor.opendashboard.request.CasesCountDetails;
import com.dure.imonitor.opendashboard.request.CasesRaisedRequest;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.opendashboard.request.DistrictOptionRequest;
import com.dure.imonitor.opendashboard.request.DistrictSurveyRequest;
import com.dure.imonitor.opendashboard.request.GlobalCountersRequest;
import com.dure.imonitor.opendashboard.request.HealthFacilityOptionRequest;
import com.dure.imonitor.opendashboard.request.HumanRightsCasesRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.StatusRequest;
import com.dure.imonitor.opendashboard.request.SubCountyOptionRequest;
import com.dure.imonitor.opendashboard.request.SurveyRequest;
import com.dure.imonitor.opendashboard.response.CasesOptionResponseDetails;
import com.dure.imonitor.opendashboard.response.CountyOptionResponse;
import com.dure.imonitor.opendashboard.response.DistrictOptionResponse;
import com.dure.imonitor.opendashboard.response.DistrictSurveyResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByServicesResponse;
import com.dure.imonitor.opendashboard.response.GetCasesCountByStatusResponse;
import com.dure.imonitor.opendashboard.response.GetCasesReportedOverTimeResponse;
import com.dure.imonitor.opendashboard.response.HealthFacilityOptionResponse;
import com.dure.imonitor.opendashboard.response.StatusResponseResult;
import com.dure.imonitor.opendashboard.service.OpenDashboardService;
import com.dure.imonitor.opendashboard.survey.OpenDashboardSurvey;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetMonthWiseUsersCountRequest;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/v1.0/opendashboard/")
public class OpenDashboardController {
	
	@Autowired
	private OpenDashboardService openDashboardService;
	
	@Autowired
	private OpenDashboardSurvey openDashboardSurvey;
	
	private static final Logger logger = LogManager.getLogger(OpenDashboardController.class);
	
	@PostMapping("/getCasesCountByStatus")
	public ResponseDTO<GetCasesCountByStatusResponse> getCasesCountByStatus(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCasesCountByStatusResponse> responseDTO = new ResponseDTO<GetCasesCountByStatusResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getCasesCountByStatus(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getCasesCountByServices")
	public ResponseDTO<GetCasesCountByServicesResponse> getCasesCountByServices(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByServices method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCasesCountByServicesResponse> responseDTO = new ResponseDTO<GetCasesCountByServicesResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getCasesCountByServices(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getCasesReportedOverTime")
	public ResponseDTO<GetCasesReportedOverTimeResponse> getCasesReportedOverTime(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesReportedOverTime method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCasesReportedOverTimeResponse> responseDTO = new ResponseDTO<GetCasesReportedOverTimeResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getCasesReportedOverTime(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	
	@PostMapping("/getServiceWiseStatusCounter")
	public ResponseDTO<Map<String,Map<String,Long>>> getServiceWiseStatusCounter(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Map<String,Long>>> responseDTO = new ResponseDTO<Map<String,Map<String,Long>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getServiceWiseStatusCounter(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	
	
	@PostMapping("/countiesOrUserTypeReportingCases")
	public ResponseDTO<Map<String,Long>> countiesOrUserTypeReportingCases(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<Map<String,Long>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.countiesOrUserTypeReportingCases(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/distributionOfHumanRights")
	public ResponseDTO<Map<String,Long>> distributionOfHumanRights(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<Map<String,Long>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.distributionOfHumanRights(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/distributionOfHumanRightsIssues")
	public ResponseDTO<List<Map<String,Map<String,Long>>>> distributionOfHumanRightsIssues(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<Map<String,Map<String,Long>>>> responseDTO = new ResponseDTO<List<Map<String,Map<String,Long>>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.distributionOfHumanRightsIssues(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/casesReportedUnderCommodities")
	public ResponseDTO<List<Map<String,Map<String,Long>>>> casesReportedUnderCommodities(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<Map<String,Map<String,Long>>>> responseDTO = new ResponseDTO<List<Map<String,Map<String,Long>>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.casesReportedUnderCommodities(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/consumablesReportedAsStockOut")
	public ResponseDTO<Map<String,Map<String,Long>>> consumablesReportedAsStockOut(@RequestBody OpenDashboardRequest openDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceWiseStatusCounter method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Map<String,Long>>> responseDTO = new ResponseDTO<Map<String,Map<String,Long>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.consumablesReportedAsStockOut(openDashboardRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getCountyOptions")
	public ResponseDTO<CountyOptionResponse> getCountyOptions(@RequestBody CountyOptionRequest CountyOptionRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCountyOptions method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<CountyOptionResponse> responseDTO = new ResponseDTO<CountyOptionResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getCountyOptions(CountyOptionRequest));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSubCountyOptions")
	public ResponseDTO<SubCountyOptionResponse> getSubCountyOptions(@RequestBody SubCountyOptionRequest subCountyOptionRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getSubCountyOptions method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<SubCountyOptionResponse> responseDTO = new ResponseDTO<SubCountyOptionResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardService.getSubCountyOptions(subCountyOptionRequest));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/casesCountForOpenDashboard")
	public ResponseDTO<List<CasesOptionResponseDetails>> casesCountForOpenDashboard(@RequestBody CasesRaisedRequest casesRaisedRequest ,HttpServletResponse httpServletResponse) throws ParseException {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<CasesOptionResponseDetails>> responseDTO = new ResponseDTO<List<CasesOptionResponseDetails>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(openDashboardService.casesCountForOpenDashboard(casesRaisedRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/casesCountBasedOnStatus")
	public ResponseDTO<List<CasesCountDetails>> casesCountBasedOnStatus(@RequestBody CasesRaisedRequest casesRaisedRequest ,HttpServletResponse httpServletResponse) throws ParseException {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<CasesCountDetails>> responseDTO = new ResponseDTO<List<CasesCountDetails>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(openDashboardService.casesCountBasedOnStatus(casesRaisedRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/casesReportedUnderHumanRights")
	public ResponseDTO<Map<String,Map<String,Long>>> casesReportedUnderHumanRights(@RequestBody HumanRightsCasesRequest humanRightsCasesRequest ,HttpServletResponse httpServletResponse) throws ParseException {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Map<String,Long>>> responseDTO = new ResponseDTO<Map<String,Map<String,Long>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(openDashboardService.casesReportedUnderHumanRights(humanRightsCasesRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	@PostMapping("/getGlobalCounters")
	public ResponseDTO<Map<String,Long>> getGlobalCounters(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<Map<String,Long>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getGlobalCounters(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSurveyCategoryMonthWiseChart")
	public ResponseDTO<Map<String,Map<String,Integer>>> getSurveyCategoryMonthWiseChart(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Map<String,Integer>>> responseDTO = new ResponseDTO<Map<String,Map<String,Integer>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getSurveyCategoryMonthWiseChart(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSurveyCategoryDistributionChart")
	public ResponseDTO<Map<String,Integer>> getSurveyCategoryDistributionChart(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Integer>> responseDTO = new ResponseDTO<Map<String,Integer>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getSurveyCategoryDistributionChart(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSurveyCategoryDistributionBasedOnGenderChart")
	public ResponseDTO<Map<String,Map<String,Integer>>> getSurveyCategoryDistributionBasedOnGenderChart(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Map<String,Integer>>> responseDTO = new ResponseDTO<Map<String,Map<String,Integer>>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getSurveyCategoryDistributionBasedOnGenderChart(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getSurveyDetailsBasedOnCategory")
	public ResponseDTO<Map<Long,String>> getSurveyDetailsBasedOnCategory(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<Long,String>> responseDTO = new ResponseDTO<Map<Long,String>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getSurveyDetailsBasedOnCategory(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getUsersCounters")
	public ResponseDTO<Map<String,Long>> getUsersCounters(@RequestBody GlobalCountersRequest globalCountersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getUsersCounters method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<Map<String,Long>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getUsersCounters(globalCountersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getMonthWiseOnboardedUsersCount")
	public ResponseDTO<Map<String, Integer>> getMonthWiseOnboardedUsersCount(@RequestBody GetMonthWiseUsersCountRequest getMonthWiseUsersCountRequest ,HttpServletResponse httpServletResponse) {

		logger.info("OpenDashboardController - Inside getCasesCountByStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Map<String, Integer>> responseDTO = new ResponseDTO<Map<String, Integer>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					
					responseDTO.setData(openDashboardSurvey.getMonthWiseOnboardedUsersCount(getMonthWiseUsersCountRequest));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	

	 @PostMapping("/getSurveyCountDistrictWiseForMap")
	    public ResponseDTO<List<DistrictSurveyResponse>> getSurveyCountDistrictWiseForMap(
	            @RequestBody DistrictSurveyRequest districtSurveyRequest, HttpServletResponse httpServletResponse) {

	        logger.info("SurveyController - Inside getSurveyCountDistrictWiseForMap method");

	        ResponseDTO<List<DistrictSurveyResponse>> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        try {
	            List<DistrictSurveyResponse> surveyData = openDashboardSurvey.getSurveyCountDistrictWiseForMap(districtSurveyRequest );

	            responseDTO.setData(surveyData);
	            responseDTO.setMessage("Survey data fetched successfully");
	            httpStatusCode = HttpStatus.OK.value();
	        } catch (Exception e) {
	            logger.error("Error fetching survey data", e);
	            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	            responseDTO.setMessage("An error occurred while processing the request");
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);
	        return responseDTO;
	    }
	 
	 @PostMapping("/getSurveyResponseCountsForDiagnosedUsers")
	 public ResponseDTO<Map<String, Long>> getSurveyResponseCountsForDiagnosedUsers(
			 @RequestBody DistrictSurveyRequest districtSurveyRequest, HttpServletResponse httpServletResponse) {

	     logger.info("SurveyController - Inside getSurveyResponseCountsForDiagnosedUsers method with communityId: {}", districtSurveyRequest.getCommunityId());

	     ResponseDTO<Map<String, Long>> responseDTO = new ResponseDTO<>();
	     int httpStatusCode;

	     try {
	         Map<String, Long> surveyResponseCounts = openDashboardSurvey.getSurveyResponseCountsForDiagnosedUsers(districtSurveyRequest);

	         responseDTO.setData(surveyResponseCounts);
	         responseDTO.setMessage("Survey response counts fetched successfully");
	         httpStatusCode = HttpStatus.OK.value();
	     } catch (Exception e) {
	         logger.error("Error fetching survey response counts", e);
	         httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	         responseDTO.setMessage("An error occurred while processing the request");
	     }

	     httpServletResponse.setStatus(httpStatusCode);
	     responseDTO.setStatus(httpStatusCode);
	     return responseDTO;
	 }
	 
	 @PostMapping("/surveyDependentCountForOpenDashboard")
		public ResponseDTO<Map<String,Map<String,Integer>>> surveyDependentCountForOpenDashboard(@RequestBody SurveyRequest surveyRequest ,HttpServletResponse httpServletResponse) {

			logger.info("OpenDashboardController - Inside surveyDependentCountForOpenDashboard method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<Map<String,Map<String,Integer>>> responseDTO = new ResponseDTO<Map<String,Map<String,Integer>>>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						
						responseDTO.setData(openDashboardSurvey.surveyDependentCountForOpenDashboard(surveyRequest,userDTO));
						responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}
	 
		@PostMapping("/surveyCountForOpenDashboard")
		public ResponseDTO<List<CasesOptionResponseDetails>> surveyCountForOpenDashboard(@RequestBody SurveyRequest surveyRequest ,HttpServletResponse httpServletResponse) {

			logger.info("OpenDashboardController - Inside surveyCountForOpenDashboard method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<List<CasesOptionResponseDetails>> responseDTO = new ResponseDTO<List<CasesOptionResponseDetails>>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						
						responseDTO.setData(openDashboardSurvey.surveyCountForOpenDashboard(surveyRequest,userDTO));
						responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SURVEY_LIST);
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}
		
		@PostMapping("/getHealthFacilityOptions")
		public ResponseDTO<HealthFacilityOptionResponse> getHealthFacilityOptions(@RequestBody HealthFacilityOptionRequest districtOptionRequest ,HttpServletResponse httpServletResponse) {

			logger.info("CaseSetController - Inside getHealthFacilityOptions method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<HealthFacilityOptionResponse> responseDTO = new ResponseDTO<HealthFacilityOptionResponse>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						
						responseDTO.setData(openDashboardSurvey.getHealthFacilityOptions(districtOptionRequest));
						responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}
		
		@PostMapping("/getDistrictOptions")
		public ResponseDTO<DistrictOptionResponse> getDistrictOptions(@RequestBody DistrictOptionRequest districtOptionRequest ,HttpServletResponse httpServletResponse) {

			logger.info("CaseSetController - Inside getDistrictOptions method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<DistrictOptionResponse> responseDTO = new ResponseDTO<DistrictOptionResponse>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						
						responseDTO.setData(openDashboardSurvey.getDistrictOptions(districtOptionRequest));
						responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}
		
		
		@PostMapping("/getAssistedAndNormalUserCaseCounts")
		public ResponseDTO<Map<String,Long>> getAssistedAndNormalUserCaseCounts(@RequestBody OpenDashboardRequest openDashboardRequest, HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getUserCaseCounts method");

		    ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;

		    try {
		    	Map<String,Long> result = openDashboardService.getAssistedAndNormalUserCaseCounts(openDashboardRequest);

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
		
		@PostMapping("/getCasesByThematicArea")
		public ResponseDTO<Map<String,Map<String,Integer>>> getCasesByThematicArea(@RequestBody OpenDashboardRequest openDashboardRequest, HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getUserCaseCounts method");

		    ResponseDTO<Map<String,Map<String,Integer>>> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;

		    try {
		    	 Map<String, Map<String, Integer>> result = openDashboardService.getCasesByThematicArea(openDashboardRequest);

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

		
		@PostMapping("/getTableData")
		public ResponseDTO<Map<String , Map<String, Map<String, Integer>>>> getTableData(@RequestBody OpenDashboardRequest openDashboardRequest, HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getUserCaseCounts method");

		    ResponseDTO<Map<String , Map<String, Map<String, Integer>>>> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;

		    try {
		    	Map<String , Map<String, Map<String, Integer>>> result = openDashboardService.getTableData(openDashboardRequest);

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
		
		
		@PostMapping("/getStackData")
		public ResponseDTO<Map<String, Map<String, Map<String, Integer>>>> getTBStackedBarChartData(@RequestBody OpenDashboardRequest openDashboardRequest, HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getUserCaseCounts method");

		    ResponseDTO<Map<String, Map<String, Map<String, Integer>>>> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;

		    try {
		    	Map<String, Map<String, Map<String, Integer>>> result = openDashboardService.getTBStackedBarChartData(openDashboardRequest);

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

		
		@PostMapping("/getWhatsAppUsers")
		public ResponseDTO<List<Map<String, String>>> getWhatsAppUsers(@RequestBody OpenDashboardRequest openDashboardRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("CaseSetController - Inside getUserCaseCounts method");

			ResponseDTO<List<Map<String, String>>> responseDTO = new ResponseDTO<>();

			int httpStatusCode;

			try {
				List<Map<String, String>> result = openDashboardSurvey.getWhatsAppUsers(openDashboardRequest);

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
		
		@PostMapping("/getMalariaLineChart")
		public ResponseDTO<Map<String, Map<String, Map<String, Map<String, Integer>>>>> getMalariaLineChart(
		        @RequestBody OpenDashboardRequest openDashboardRequest,
		        HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getMalariaLineChart method");

		    ResponseDTO<Map<String, Map<String, Map<String, Map<String, Integer>>>>> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		        Map<String, Map<String, Map<String, Map<String, Integer>>>> result =
		                openDashboardService.getMalariaLineChart(openDashboardRequest);

		        responseDTO.setData(result);
		        responseDTO.setMessage("Malaria line chart retrieved successfully");
		        httpStatusCode = HttpStatus.OK.value();

		    } catch (Exception e) {
		        logger.error("Error while getting malaria line chart", e);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("Something went wrong while retrieving malaria line chart");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}

		
		 
	
		@PostMapping("/getWordCloudDataByCategory")
		public ResponseDTO<Map<String, Object>> getWordCloudDataByCategory(
		        @RequestBody OpenDashboardRequest openDashboardRequest,
		        HttpServletResponse httpServletResponse) {

		    logger.info("CaseSetController - Inside getWordCloudDataByCategory method");

		    ResponseDTO<Map<String, Object>> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		    	Map<String, Object> result =openDashboardService.getWordCloudDataByCategory(openDashboardRequest);

		        responseDTO.setData(result);
		        responseDTO.setMessage("getWordCloudDataByCategory retrieved successfully");
		        httpStatusCode = HttpStatus.OK.value();

		    } catch (Exception e) {
		        logger.error("Error while getting getWordCloudDataByCategory ", e);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("Something went wrong while getWordCloudDataByCategory");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}

		
		
		@PostMapping("/counterForMandE")
		public ResponseDTO<StatusResponseResult> counterForMandE(
		        @RequestBody StatusRequest request,
		        HttpServletResponse httpServletResponse) {
		    logger.info("OpenDashboard - Inside counterForMandE method");

		    ResponseDTO<StatusResponseResult> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		    	
		        responseDTO.setData(openDashboardService.getStatusResponseCounters(request));
		        responseDTO.setMessage("counterForMandE retrieved successfully");
		        httpStatusCode = HttpStatus.OK.value();

		    } catch (Exception e) {
		        logger.error("Error while getting counterForMandE ", e);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("Something went wrong while counterForMandE");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}
		
		
		@PostMapping("/serviceCounter")
		public ResponseDTO<Map<String,Long>> serviceCaseCounter(
		        @RequestBody StatusRequest request,
		        HttpServletResponse httpServletResponse) {
		    logger.info("OpenDashboard - Inside counterForMandE method");

		    ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		    	
		        responseDTO.setData(openDashboardService.serviceCaseCounter(request));
		        responseDTO.setMessage("serviceCaseCounter retrieved successfully");
		        httpStatusCode = HttpStatus.OK.value();

		    } catch (Exception e) {
		        logger.error("Error while getting serviceCaseCounter ", e);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("Something went wrong while serviceCaseCounter");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}
}
