package com.dure.imonitor.cases.controller;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CommunityCaseStatus;
import com.dure.imonitor.cases.model.CommunityCaseSupport;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.cases.request.AddCaseStatusForCommunityRequest;
import com.dure.imonitor.cases.request.AddCommunityCaseSupportRequest;
import com.dure.imonitor.cases.request.AddUpdateIndicatorMappingRequest;
import com.dure.imonitor.cases.request.AddUpdateIndicatorQuestionMappingRequest;
import com.dure.imonitor.cases.request.AssignResponderToCaseIdRequest;
import com.dure.imonitor.cases.request.BulkCaseForServiceRequest;
import com.dure.imonitor.cases.request.CaseChatDataExcelRequest;
import com.dure.imonitor.cases.request.CasesAndUserResposeForMap;
import com.dure.imonitor.cases.request.ChangeCaseStatusForServiceRequest;
import com.dure.imonitor.cases.request.DataAggregationForCasesRequest;
import com.dure.imonitor.cases.request.DeleteCaseSetServiceRequest;
import com.dure.imonitor.cases.request.DownloadCasePdfReportByFacilityIdRequest;
import com.dure.imonitor.cases.request.DownloadExcelForBulkUploadRequest;
import com.dure.imonitor.cases.request.DownloadPdfReportByUserIdRequest;
import com.dure.imonitor.cases.request.DownloadPdfReportRequest;
import com.dure.imonitor.cases.request.DumpServiceIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.ExcelGenerationRequest;
import com.dure.imonitor.cases.request.GetApplicantByServiceRequest;
import com.dure.imonitor.cases.request.GetCaseDatafromFirebaseRequest;
import com.dure.imonitor.cases.request.GetCaseDetailsForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForDashboardRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetCaseMultimediaDetailsForService;
import com.dure.imonitor.cases.request.GetCaseStatusesForCommunityRequest;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationRequest;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetCommunityCaseReportRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoForServiceUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetDashboardStatsForServiceRequest;
import com.dure.imonitor.cases.request.GetDistrictLineListDataRequest;
import com.dure.imonitor.cases.request.GetFilterByLocationForCommunityRequest;
import com.dure.imonitor.cases.request.GetGraphStatsCountUserWiseRequest;
import com.dure.imonitor.cases.request.GetIndicatorQuestionMappingRequest;
import com.dure.imonitor.cases.request.GetMappingIndicatorRequest;
import com.dure.imonitor.cases.request.GetPDFOneImpact;
import com.dure.imonitor.cases.request.GetParentChildQuestionDataRequest;
import com.dure.imonitor.cases.request.GetPathwayChartDataForServiceRequest;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByChannelTypeRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByCommunityIdRequest;
import com.dure.imonitor.cases.request.GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetServiceDataByUserRegistrationQuestionRequest;
import com.dure.imonitor.cases.request.GetServiceExcelGenerationRequest;
import com.dure.imonitor.cases.request.GetServiceInfoForDashboardUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetServiceQuestionsForAllLangugageRequest;
import com.dure.imonitor.cases.request.GetServiceUserDataChannelWiseRequest;
import com.dure.imonitor.cases.request.GetUserwiseAndCaseWiseCount;
import com.dure.imonitor.cases.request.GraphStatsForCaseSetServiceRequest;
import com.dure.imonitor.cases.request.HealthWorkerCaseStatusCountRequest;
import com.dure.imonitor.cases.request.HealthWorkerUserCountRequest;
import com.dure.imonitor.cases.request.MapStatsDashboardListRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataForOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataToOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.RegistrationQuestionFilterRequest;
import com.dure.imonitor.cases.request.ReportLineListExcelGenerationRequest;
import com.dure.imonitor.cases.request.ServiceAnalyticsDataRequest;
import com.dure.imonitor.cases.request.ServiceForCascadeOfCareRequest;
import com.dure.imonitor.cases.request.ServiceIndicatorDataRequest;
import com.dure.imonitor.cases.request.ServiceWisequestionWiseReq;
import com.dure.imonitor.cases.request.ShowDropdownFlagRequest;
import com.dure.imonitor.cases.request.SurveyExcelGenerationRequest;
import com.dure.imonitor.cases.request.TopTenUsersWhoRaisedCaseRequest;
import com.dure.imonitor.cases.request.UpdateAnalyticsDataAsPerStatusRequest;
import com.dure.imonitor.cases.request.UpdateCaseSetForServiceRequest;
import com.dure.imonitor.cases.request.UpdateDependentQuestionResponseRequest;
import com.dure.imonitor.cases.request.UpdateLocationDetailsRequest;
import com.dure.imonitor.cases.request.UpdateUserDetailsRequest;
import com.dure.imonitor.cases.response.BulkUploadUserServiceDataByExcelResponse;
import com.dure.imonitor.cases.response.CaseMutliMediaDetailsForServiceResponse;
import com.dure.imonitor.cases.response.DownloadCasePdfReportByFacilityIdResponse;
import com.dure.imonitor.cases.response.DownloadExcelForBulkUploadResponse;
import com.dure.imonitor.cases.response.DownloadPdfReportByUserIdResponse;
import com.dure.imonitor.cases.response.DownloadPdfReportResponse;
import com.dure.imonitor.cases.response.GetApplicantDetailsByServiceId;
import com.dure.imonitor.cases.response.GetCaseListForDashboardResponse;
import com.dure.imonitor.cases.response.GetCaseListForInboxResponse;
import com.dure.imonitor.cases.response.GetCaseListForServiceResponse;
import com.dure.imonitor.cases.response.GetCasesInfoByUserRegistrationResponse;
import com.dure.imonitor.cases.response.GetDashboardStatsForServiceResponse;
import com.dure.imonitor.cases.response.GetDistrictLineListDataResponse;
import com.dure.imonitor.cases.response.GetGraphStatsCountUserWiseResponse;
import com.dure.imonitor.cases.response.GetIndicatorQuestionMappingResponse;
import com.dure.imonitor.cases.response.GetMasterIndicatorMappingResponse;
import com.dure.imonitor.cases.response.GetParentChildQuestionDataResponse;
import com.dure.imonitor.cases.response.GetPathwayChartDataForServiceResponse;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.cases.response.GetServiceAnalysisByChannelTypeResponse;
import com.dure.imonitor.cases.response.GetServiceAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GetServiceDataByUserRegistrationQuestionResponse;
import com.dure.imonitor.cases.response.GetServiceIndicatorDataWithGlobalFiltersResponse;
import com.dure.imonitor.cases.response.GetServiceInfoForDashboardUsingCommunityIdResponse;
import com.dure.imonitor.cases.response.GetServiceQuestionsForAllLangugageResponse;
import com.dure.imonitor.cases.response.GetServiceUserDataChannelWiseResponse;
import com.dure.imonitor.cases.response.GetSupportAnalysisByCommunityIdResponse;
import com.dure.imonitor.cases.response.GraphStatsForCaseSetServiceResponse;
import com.dure.imonitor.cases.response.HealthWorkerCaseStatusCountResponse;
import com.dure.imonitor.cases.response.HealthWorkerUserStatusCountResponse;
import com.dure.imonitor.cases.response.IndicatorResponse;
import com.dure.imonitor.cases.response.MapStatsDashboardResponse;
import com.dure.imonitor.cases.response.RegistrationQuestionFilterResponse;
import com.dure.imonitor.cases.response.ReportLineListExcelGenerationResponse;
import com.dure.imonitor.cases.response.ServiceAnalyticsDataResponse;
import com.dure.imonitor.cases.response.ServiceExcelGenerationResponse;
import com.dure.imonitor.cases.response.ServiceForCascadeOfCareResponse;
import com.dure.imonitor.cases.response.ServiceIndicatorDataResponse;
import com.dure.imonitor.cases.response.ShowDropdownFlagResponse;
import com.dure.imonitor.cases.response.TopTenUsersWhoRaisedCaseResponse;
import com.dure.imonitor.cases.response.UploadExcelForBulkUploadResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cases.service.response.CaseDetailsForServiceResponse;
import com.dure.imonitor.community.request.GlobalFiltersRequest;
import com.dure.imonitor.core.config.DownloadInputStreamResource;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.request.UserCheckInRequest;
import com.mongodb.BasicDBObject;
import com.mongodb.lang.Nullable;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import net.sf.json.JSONArray;

@RestController
@RequestMapping("/v1.0/caseSetForService")
public class CaseSetServiceController {

	private static final Logger logger = LogManager.getLogger(CaseSetServiceController.class);
	
	@Autowired
	CaseSetService caseSetService;
		
	@Autowired
    private DownloadInputStreamResource downloadInputStreamResource;
	
	@Autowired
	private SurveyService surveyService;
	
	@Value("${dure.report.linelist.excel.path}")
	private String reportlinelistpath;
	
	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepo;
	
	@Value("${dure.community.linelist.excel.path}")
	private String communitylinelistpath;

	@PostMapping("/addCaseForService")
	public ResponseDTO<String> addCaseForService(@RequestBody AddCaseForServiceRequest addCaseForServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addCaseForService method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();
		        ResponseDTO <String> responseDTO = new ResponseDTO<String>();
		        JSONArray suggestedReplies = new JSONArray();
		        int httpStatusCode;
// Added Comment for Test
				if (Objects.nonNull(userDTO)) {
					CaseSetForService caseSetForService = caseSetService.addCaseForService(addCaseForServiceRequest, userDTO);
		            responseDTO.setData("Case-set service addedd successfully");
		            responseDTO.setMessage("Case-set service addedd successfully");
		            suggestedReplies.add(Long.valueOf(caseSetForService.getId()));
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				responseDTO.setSuggested_replies(suggestedReplies);
				return responseDTO;
	}
	
	

	@PostMapping("/getCaseListForService")
	public ResponseDTO<GetCaseListForServiceResponse> getCaseListForService(@RequestBody GetCaseListForServiceRequest getCaseListForServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseListForService method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCaseListForServiceResponse> responseDTO = new ResponseDTO<GetCaseListForServiceResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseListForService(getCaseListForServiceRequest,userDTO));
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
	
	
	@PostMapping("/getCaseListForInbox")
	public ResponseDTO<GetCaseListForInboxResponse> getCaseListForInbox(@RequestBody GetCaseListForServiceRequest getCaseListForServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseListForInbox method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCaseListForInboxResponse> responseDTO = new ResponseDTO<GetCaseListForInboxResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseListForInbox(getCaseListForServiceRequest,userDTO));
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
	

	@PostMapping("/getCaseDetailsForService")
	public ResponseDTO<CaseDetailsForServiceResponse> getCaseDetailsForService(@RequestBody GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseDetailsForService method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<CaseDetailsForServiceResponse> responseDTO = new ResponseDTO<CaseDetailsForServiceResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseDetailsForService(getCaseDetailsForServiceRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getCaseMultimediaDetailsForService")
			public ResponseDTO<CaseMutliMediaDetailsForServiceResponse> getCaseMultimediaDetailsForService(@RequestBody GetCaseMultimediaDetailsForService getCaseMultimediaDetailsForServiceRequest ,HttpServletResponse httpServletResponse) {
		logger.info("CaseSetController - Inside getCaseDetailsForService method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<CaseMutliMediaDetailsForServiceResponse> responseDTO = new ResponseDTO<CaseMutliMediaDetailsForServiceResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseMultimediaDetailsForService(getCaseMultimediaDetailsForServiceRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_MULTIMEDIA_SERVICE);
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
	public ResponseDTO<GetDashboardStatsForServiceResponse> getDashboardStats(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody GetDashboardStatsForServiceRequest getDashboardStatsForServiceRequest,	HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetDashboardStatsForServiceResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getDashboardStatsForCaseSetService(getDashboardStatsForServiceRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_DASHBOARD_STATS);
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
	public ResponseDTO<List<GraphStatsForCaseSetServiceResponse>> getGraphStats(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GraphStatsForCaseSetServiceRequest graphStatsForCaseSetServiceRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getGraphStats method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GraphStatsForCaseSetServiceResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					caseSetService.getGraphStatsForCaseSetServiceResponse(graphStatsForCaseSetServiceRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_GRAPH_STATS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);	

		return responseDTO;
	}
	
	// changes done by rahul on 13102020
	
	@PutMapping("/ChangeCaseStatusForService")
	public ResponseDTO<String> changeCaseStatusForService(@RequestBody ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateCaseStatusForService method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.changeCaseStatusForService(changeCaseStatusForServiceRequest,userDTO));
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
	
	
	@PostMapping("/getCaseListForMap")
	public ResponseDTO<CasesAndUserResposeForMap> getCaseListForMap(@RequestBody GetCaseListForServiceRequest getCaseListForServiceRequest,HttpServletResponse httpServletResponse) {
	    logger.info("CaseServiceController - Inside getCaseListForMap method");

	    ResponseDTO<CasesAndUserResposeForMap> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;
	    
	    try {
	        // Fetch both case and user registration data
	    	CasesAndUserResposeForMap response = caseSetService.getCaseListForMap(getCaseListForServiceRequest, new UserDTO());
	        
	        // Set response data
	        responseDTO.setData(response);
	        httpStatusCode = 200;  
	    } catch (Exception e) {
	        logger.error("Error while fetching case list or user registration data: {}", e.getMessage());
	        httpStatusCode = 500;  
	        responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	    }

	    httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		
		return responseDTO;
	}

	@PostMapping("/downloadPdfReportByCaseId")
	public ResponseDTO<DownloadPdfReportResponse> downloadPdfReportByCaseId(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody DownloadPdfReportRequest downloadPdfReportRequest,
			HttpServletResponse httpServletResponse) throws IOException {

		logger.info("CaseSetController - Inside downloadPdfReportByCaseId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadPdfReportResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.downloadPdfReportByCaseId(downloadPdfReportRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		/*
		 * DownloadPdfReportResponse downloadPdfReportResponse =
		 * caseSetService.downloadPdfReportByCaseId(downloadPdfReportRequest, userDTO);
		 * String fileName = downloadPdfReportResponse.getMessage(); return
		 * downloadInputStreamResource.downloadFile(fileName,
		 * FilenameUtils.getExtension(fileName));
		 */
		 
  }
	@PostMapping("/getServiceAnalysisByCommunityId")
	public ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>> getServiceAnalysisByCommunityId(@RequestBody GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceAnalysisByCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.getServiceAnalysisByCommunityId(getServiceAnalysisByCommunityIdRequest,userDTO));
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
	
	
	
	
	@PostMapping("/getServiceInfoForDashboardUsingCommunityId")
	public ResponseDTO<List<GetServiceInfoForDashboardUsingCommunityIdResponse>> getServiceInfoForDashboardUsingCommunityId(@RequestBody GetServiceInfoForDashboardUsingCommunityIdRequest getServiceInfoForDashboardUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceInfoForDashboardUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetServiceInfoForDashboardUsingCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetServiceInfoForDashboardUsingCommunityIdResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getServiceInfoForDashboardUsingCommunityId(getServiceInfoForDashboardUsingCommunityIdRequest,userDTO));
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
	
	@PostMapping("/getApplicantDetailsByServiceId")
	public ResponseDTO<List<GetApplicantDetailsByServiceId>> getApplicantDetailsByServiceId(@RequestBody GetApplicantByServiceRequest getApplicantByServiceRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getApplicantDetailsByServiceId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetApplicantDetailsByServiceId>> responseDTO = new ResponseDTO<List<GetApplicantDetailsByServiceId>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getApplicantDetailsByServiceId(getApplicantByServiceRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_SERVICE_ID);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/getFilerByLocationForCommunityId")
	public ResponseDTO<JSONArray> getFilerByLocationForCommunityId(@RequestBody GetFilterByLocationForCommunityRequest getFilterByLocationForCommunityRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getFilerByLocationForCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getFilerByLocationForCommunityId(getFilterByLocationForCommunityRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_LOCATION_FILTER_LIST);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/registrationQuestionFilterList")
	public ResponseDTO<RegistrationQuestionFilterResponse> registrationQuestionFilterList(@RequestBody RegistrationQuestionFilterRequest registrationQuestionFilterRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetServiceController - Inside registrationQuestionFilterList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<RegistrationQuestionFilterResponse> responseDTO = new ResponseDTO<RegistrationQuestionFilterResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.registrationQuestionFilterList(registrationQuestionFilterRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_STATIC_CONTENT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/deleteCaseSetService")
	public ResponseDTO<String> deleteCaseSetService(@RequestBody DeleteCaseSetServiceRequest deleteCaseSetServiceRequest, HttpServletResponse httpServletResponse) {
		logger.info("CaseSetServiceController - Inside deleteCaseSetService method");
		
		  ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(caseSetService.deleteCaseSetService(deleteCaseSetServiceRequest, userDTO));
	            responseDTO.setMessage(AppMessages.MSG_CASE_FOR_SERVICE_DELETED);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	}
	
	@PostMapping("/getDashboardChartInfoForServiceUsingCommunityId")
	public ResponseDTO<JSONArray> getDashboardChartInfoForServiceUsingCommunityId(@RequestBody GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoForServiceUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoForServiceUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getDashboardChartInfoForServiceUsingCommunityId(getDashboardChartInfoForServiceUsingCommunityIdRequest,userDTO));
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
	
	@PutMapping("/addCommunityCaseSupport")
	public ResponseDTO<String> addCommunityCaseSupport(@RequestBody AddCommunityCaseSupportRequest addCommunityCaseSupport ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addCommunityCaseSupport method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.addCommunityCaseSupport(addCommunityCaseSupport,userDTO));
					responseDTO.setMessage(AppMessages.ADD_CASE_SUPPORT);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/getCommunityCaseReport")
	public ResponseDTO<List<CommunityCaseSupport>> getCommunityCaseReport(@RequestBody GetCommunityCaseReportRequest getCommunityCaseReportRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCommunityCaseReport method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<CommunityCaseSupport>> responseDTO = new ResponseDTO<List<CommunityCaseSupport>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.getCommunityCaseReport(getCommunityCaseReportRequest,userDTO));
					responseDTO.setMessage(AppMessages.GET_CASE_REPORT);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}

	@PostMapping("/getCaseListForDashboard")
	public ResponseDTO<List<GetCaseListForDashboardResponse>> getCaseListForDashboard(@RequestBody GetCaseListForDashboardRequest getCaseListForDashboardRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseListForDashboard method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetCaseListForDashboardResponse>> responseDTO = new ResponseDTO<List<GetCaseListForDashboardResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseListForDashboard(getCaseListForDashboardRequest,userDTO));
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
	
//	@PostMapping("/getCaseListUsingStatusForDashboard")
//	public ResponseDTO<List<GetCaseListUsingStatusForDashboardResponse>> getCaseListUsingStatusForDashboard(@RequestBody GetCaseListUsingStatusForDashboardRequest getCaseListUsingStatusForDashboardRequest ,HttpServletResponse httpServletResponse) {
//
//		logger.info("CaseSetController - Inside getCaseListForDashboard method");
//		// TODO: Need to define logic for token generation
//				UserDTO userDTO = new UserDTO(); 
//
//				ResponseDTO<List<GetCaseListUsingStatusForDashboardResponse>> responseDTO = new ResponseDTO<List<GetCaseListUsingStatusForDashboardResponse>>();
//
//				int httpStatusCode;
//				if (Objects.nonNull(userDTO)) {
//
//					responseDTO.setData(caseSetService.getCaseListUsingStatusForDashboard(getCaseListUsingStatusForDashboardRequest,userDTO));
//					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST);
//					httpStatusCode = HttpStatus.OK.value();
//				} else {
//					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
//					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
//				}
//
//				httpServletResponse.setStatus(httpStatusCode);
//				responseDTO.setStatus(httpStatusCode);
//
//				return responseDTO;
//	}	
	@PostMapping("/getDashboardChartInfoUsingCommunity")
	public ResponseDTO<List<IndicatorResponse>> getServiceInfoForDashboardUsingCommunity(@RequestBody GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<IndicatorResponse>> responseDTO = new ResponseDTO<List<IndicatorResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getDashboardChartInfoUsingCommunity(getDashboardChartInfoUsingCommunityIdRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/getServiceSupportAnalysisByCommunityId")
	public ResponseDTO<GetSupportAnalysisByCommunityIdResponse> getServiceSupportAnalysisByCommunityId(@RequestBody GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceSupportAnalysisByCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

			ResponseDTO<GetSupportAnalysisByCommunityIdResponse> responseDTO = new ResponseDTO<GetSupportAnalysisByCommunityIdResponse>();
				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
								
					responseDTO.setData(caseSetService.getServiceSupportAnalysisByCommunityId(getServiceAnalysisByCommunityIdRequest,userDTO));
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
	
	
	@PostMapping("/bulkCaseForService")
	public ResponseDTO<String> bulkCaseForService(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody BulkCaseForServiceRequest bulkCaseForServiceRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside bulkUserRegistration method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.bulkCaseForService(bulkCaseForServiceRequest, userDTO));
			responseDTO.setMessage("Case-set service addedd successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/assignResponderToCaseId")
	public ResponseDTO<String> assignResponderToCaseId(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody AssignResponderToCaseIdRequest assignResponderToCaseIdRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside bulkUserRegistration method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.assignResponderToCaseId(assignResponderToCaseIdRequest, userDTO));
			responseDTO.setMessage("Case assign to responder successfully");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getMapStatsForDashboard")
	public ResponseDTO<MapStatsDashboardResponse> getMapStatsForDashboard(
			@RequestBody MapStatsDashboardListRequest request, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addServiceSection method");

		ResponseDTO<MapStatsDashboardResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(caseSetService.getMapStatsForDashboard(request.getCommunityId(), request.getServiceId(),
					request.getQuestionId()));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_SECTION_LIST);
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
		caseSetService.removeDataFromCache();
	}
	
	@PostMapping("/getCasesInfoByUserRegistration")
	public ResponseDTO<GetCasesInfoByUserRegistrationResponse> getCasesInfoByUserRegistration(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("CaseSetServiceController - Inside getCasesInfoByUserRegistration method");

		ResponseDTO<GetCasesInfoByUserRegistrationResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getCasesInfoByUserRegistration(getCasesInfoByUserRegistrationRequest, userDTO));
			responseDTO.setMessage("Cases Info Retrieved");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getServiceAnalysisByChannelType")
	public ResponseDTO<GetServiceAnalysisByChannelTypeResponse> getServiceAnalysisByChannelType(@RequestBody GetServiceAnalysisByChannelTypeRequest getServiceAnalysisByChannelTypeRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceAnalysisByChannelType method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetServiceAnalysisByChannelTypeResponse> responseDTO = new ResponseDTO<GetServiceAnalysisByChannelTypeResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getServiceAnalysisByChannelTypeResponse(getServiceAnalysisByChannelTypeRequest,userDTO));
					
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
	
	@PostMapping("/downloadPdfReportByUserId")
	public ResponseDTO<DownloadPdfReportByUserIdResponse> downloadPdfReportByUserId(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside downloadPdfReportByCaseId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadPdfReportByUserIdResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.downloadPdfReportByUserId(downloadPdfReportByUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/saveCaseStatusForCommunity")
	public ResponseDTO<String> addCaseStatusForCommunity(@RequestBody AddCaseStatusForCommunityRequest addCaseStatusForCommunityRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addCaseStatusForCommunity method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();
		        ResponseDTO <String> responseDTO = new ResponseDTO<String>();
		        JSONArray suggestedReplies = new JSONArray();
		        int httpStatusCode;

				if (Objects.nonNull(userDTO)) {
				
		            responseDTO.setData(caseSetService.addCaseStatusForCommunity(addCaseStatusForCommunityRequest, userDTO));
		            responseDTO.setMessage("Case-set service addedd successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				responseDTO.setSuggested_replies(suggestedReplies);
				return responseDTO;
	}
	
	@PostMapping("/getCaseStatusesForCommunity")
	public ResponseDTO<CommunityCaseStatus> getCaseStatusesForCommunity(@RequestBody GetCaseStatusesForCommunityRequest getCaseStatusForCommunityRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseStatusesForCommunity method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();
		        ResponseDTO <CommunityCaseStatus> responseDTO = new ResponseDTO<CommunityCaseStatus>();
		        JSONArray suggestedReplies = new JSONArray();
		        int httpStatusCode;

				if (Objects.nonNull(userDTO)) {
				
		            responseDTO.setData(caseSetService.getCaseStatusesForCommunity(getCaseStatusForCommunityRequest, userDTO));
		            responseDTO.setMessage("Case-set service addedd successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				responseDTO.setSuggested_replies(suggestedReplies);
				return responseDTO;
	}
	
	
	@PostMapping("/downloadCasePdfReportByFacilityId")
	public ResponseDTO<DownloadCasePdfReportByFacilityIdResponse> downloadCasePdfReportByFacilityId(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody DownloadCasePdfReportByFacilityIdRequest downloadCasePdfReportByFacilityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside downloadPdfReportByCaseId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadCasePdfReportByFacilityIdResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.downloadCasePdfReportByFacilityId(downloadCasePdfReportByFacilityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/updateDependentQuestionResponse")
	public ResponseDTO<String> updateDependentQuestionResponse(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody UpdateDependentQuestionResponseRequest updateDependentQuestionResponseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateDependentQuestionResponse method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.updateDependentQuestionResponse(updateDependentQuestionResponseRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/updateLocationDetails")
	public ResponseDTO<String> updateLocationDetails(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody UpdateLocationDetailsRequest updateLocationDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateLocationDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.updateLocationDetails(updateLocationDetailsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CASESET_REPORTS_DOWNLOAD);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	// this development done for migration activity by rahul on 17122021
	
	@PostMapping("/updateUserDetails")
	public ResponseDTO<String> updateUserDetails(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody UpdateUserDetailsRequest updateUserDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateLocationDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.updateUserDetails(updateUserDetailsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_UPDATED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/updateAnalyticsDataAsPerStatus")
	public ResponseDTO<String> updateAnalyticsDataAsPerStatus(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody UpdateAnalyticsDataAsPerStatusRequest updateAnalyticsDataAsPerStatusRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateLocationDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.updateAnalyticsDataAsPerStatus(updateAnalyticsDataAsPerStatusRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SERVICE_UPDATED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/getServiceAnalysisByCommunityIdWithGlobalFilters")
	public ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>> getServiceAnalysisByCommunityIdWithGlobalFilters(@RequestBody GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest ,HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();

		stopWatch.start();
		
		
		logger.info("CaseSetController - Inside getServiceAnalysisByCommunityIdWithGlobalFilters method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetServiceAnalysisByCommunityIdResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.getServiceAnalysisByCommunityIdWithGlobalFilters(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,userDTO));
					responseDTO.setDataSize(caseSetService.getServiceAnalysisDataSize(getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_GET_CASESET_SERVICE_LIST_ANALYSIS);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				stopWatch.stop();

				
				return responseDTO;
 }
	
	@PostMapping("/getCasesInfoByUserRegistrationWithGlobalFilters")
	
	public ResponseDTO<GetCasesInfoByUserRegistrationResponse> getCasesInfoByUserRegistrationWithGlobalFilters(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody GetCasesInfoByUserRegistrationWithGlobalFiltersRequest getCasesInfoByUserRegistrationWithGlobalFiltersRequest,
										 HttpServletResponse httpServletResponse) {
		long startTime = System.currentTimeMillis();
		logger.info("CaseSetServiceController - Inside getCasesInfoByUserRegistrationWithGlobalFilters method");

		ResponseDTO<GetCasesInfoByUserRegistrationResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getCasesInfoByUserRegistrationWithGlobalFilters(getCasesInfoByUserRegistrationWithGlobalFiltersRequest, userDTO));
			responseDTO.setMessage("Cases Info Retrieved");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		long endTime = System.currentTimeMillis();
		
		return responseDTO;
		
	}
	
	@PostMapping("/getCaseListForInboxWithGlobalFilters")
	public ResponseDTO<GetCaseListForInboxResponse> getCaseListForInboxWithGlobalFilters(@RequestBody GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getCaseListForInboxWithGlobalFilters method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetCaseListForInboxResponse> responseDTO = new ResponseDTO<GetCaseListForInboxResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getCaseListForInboxWithGlobalFilters(getCaseListForServiceWithGlobalFiltersRequest,userDTO));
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
	
	@PostMapping("/getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters")
	public ResponseDTO<JSONArray> getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters(@RequestBody GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoForServiceUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters(getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest,userDTO));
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
	@PostMapping("/getGraphStatsCountUserWise")
	public ResponseDTO<GetGraphStatsCountUserWiseResponse> getGraphStatsCountUserWise(@RequestBody GetGraphStatsCountUserWiseRequest getGraphStatsCountUserWiseRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDashboardChartInfoForServiceUsingCommunityId method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetGraphStatsCountUserWiseResponse> responseDTO = new ResponseDTO<GetGraphStatsCountUserWiseResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getGraphStatsCountUserWise(getGraphStatsCountUserWiseRequest,userDTO));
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
	
	
	@PostMapping("/migrateUserServiceDataForOverViewProgramDashboardData")
	public ResponseDTO<String> migrateUserServiceDataForOverViewProgramDashboardData(@RequestBody MigrateUserServiceDataForOverViewProgramDashboardDataRequest migrateUserServiceDataForOverViewProgramDashboardDataRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside migrateUserServiceDataForOverViewProgramDashboardData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.migrateUserServiceDataForOverViewProgramDashboardData(migrateUserServiceDataForOverViewProgramDashboardDataRequest,userDTO));
					responseDTO.setMessage("Data Migrated Successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	
	@PostMapping("/migrateUserServiceDataToOverViewProgramDashboardData")
	public ResponseDTO<String> migrateUserServiceDataToOverViewProgramDashboardData(@RequestBody MigrateUserServiceDataToOverViewProgramDashboardDataRequest migrateUserServiceDataToOverViewProgramDashboardDataRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside migrateUserServiceDataForOverViewProgramDashboardData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.migrateUserServiceDataToOverViewProgramDashboardData(migrateUserServiceDataToOverViewProgramDashboardDataRequest,userDTO));
					responseDTO.setMessage("Data Migrated Successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/getServiceDataByUserRegistrationQuestion")
	public ResponseDTO<GetServiceDataByUserRegistrationQuestionResponse> getServiceDataByUserRegistrationQuestion(@RequestBody GetServiceDataByUserRegistrationQuestionRequest getServiceDataByUserRegistrationQuestionRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside migrateUserServiceDataForOverViewProgramDashboardData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetServiceDataByUserRegistrationQuestionResponse> responseDTO = new ResponseDTO<GetServiceDataByUserRegistrationQuestionResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.getServiceDataByUserRegistrationQuestion(getServiceDataByUserRegistrationQuestionRequest,userDTO));
					responseDTO.setMessage("Data Successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/serviceExcelGeneration")
	public ResponseDTO<ServiceExcelGenerationResponse> serviceExcelGeneration(@RequestBody GetServiceExcelGenerationRequest getServiceExcelGenerationRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside migrateUserServiceDataForOverViewProgramDashboardData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<ServiceExcelGenerationResponse> responseDTO = new ResponseDTO<ServiceExcelGenerationResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.serviceExcelGeneration(getServiceExcelGenerationRequest,userDTO));
					responseDTO.setMessage("Data Successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/removeServiceCache")
	public ResponseDTO<String> removeServiceCache(HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside removeServiceCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.removeServiceCache());
					responseDTO.setMessage("Service Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/dumpServiceIndicatorDataUsingCommunityId")
	public ResponseDTO<String> dumpServiceIndicatorDataUsingCommunityId(@RequestBody DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside removeServiceCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.dumpServiceIndicatorDataUsingCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest,userDTO));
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
	
	@PostMapping("/getServiceIndicatorData")
	public ResponseDTO<ServiceIndicatorDataResponse> getServiceIndicatorData(@RequestBody ServiceIndicatorDataRequest serviceIndicatorDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceIndicatorData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<ServiceIndicatorDataResponse> responseDTO = new ResponseDTO<ServiceIndicatorDataResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.getServiceIndicatorData(serviceIndicatorDataRequest,userDTO));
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
	

	@PostMapping("/getParentChildQuestionData")
	public ResponseDTO<GetParentChildQuestionDataResponse> getParentChildQuestionData(@RequestBody GetParentChildQuestionDataRequest getParentChildQuestionDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getParentChildQuestionData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetParentChildQuestionDataResponse> responseDTO = new ResponseDTO<GetParentChildQuestionDataResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.getParentChildQuestionData(getParentChildQuestionDataRequest,userDTO));
					responseDTO.setMessage(DashboardMessages.MSG_GET_PARENT_CHILD_QUESTION_DATA);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
   }

	
	@PostMapping("/updateCaseSetForService")
	public ResponseDTO<String> updateCaseSetForService (@RequestBody UpdateCaseSetForServiceRequest updateCaseSetForServiceRequest,HttpServletResponse httpServletResponse){
		
		logger.info("CaseSetController - Inside UpdateCaseForService method");
	
				UserDTO userDTO = new UserDTO();
		        ResponseDTO <String> responseDTO = new ResponseDTO<String>();
		        JSONArray suggestedReplies = new JSONArray();
		        int httpStatusCode;

				if (Objects.nonNull(userDTO)) {
					CaseSetForService caseSetForService =  caseSetService.updateCaseSetForService(updateCaseSetForServiceRequest);
					
		            responseDTO.setData("Case-set service Updated successfully");
		            responseDTO.setMessage("Case-set service addedd successfully");
		            suggestedReplies.add(Long.valueOf(caseSetForService.getId()));

					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				responseDTO.setSuggested_replies(suggestedReplies);
				return responseDTO;
	}
	
	
	@PostMapping("/getServiceAnalyticsData")
	public ResponseDTO<ServiceAnalyticsDataResponse> getServiceAnalyticsData(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody ServiceAnalyticsDataRequest surveyAnalyticsDataRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<ServiceAnalyticsDataResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			
			responseDTO.setData(caseSetService.getServiceAnalyticsData(surveyAnalyticsDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SURVEY_ANALYTICS_DATA);
			
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		logger.info("ResponseDTO Data {}",responseDTO);
		return responseDTO;
	}
	
	
	@PostMapping("/downloadExcelForBulkUpload")
	public ResponseDTO<DownloadExcelForBulkUploadResponse> downloadExcelForBulkUpload(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody DownloadExcelForBulkUploadRequest downloadExcelForBulkUploadRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetServiceController - Inside downloadExcelForBulkUpload method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<DownloadExcelForBulkUploadResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.downloadExcelForBulkUpload(downloadExcelForBulkUploadRequest, userDTO));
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
	
	
	@PostMapping(value="/uploadExcelForBulkUpload", consumes = {"multipart/form-data"})
	public ResponseDTO<UploadExcelForBulkUploadResponse> uploadExcelForBulkUpload(
																	@RequestParam MultipartFile bulkUploadExcelFile,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetServiceController - Inside Excel For Bulk Upload method");

		ResponseDTO<UploadExcelForBulkUploadResponse> responseDTO = new ResponseDTO<UploadExcelForBulkUploadResponse>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.uploadExcelForBulkUpload(communityId,languageId, bulkUploadExcelFile, userDTO));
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
	
	@PostMapping(value="/bulkUploadUserServiceDataByExcel", consumes = {"multipart/form-data"})
	public ResponseDTO<BulkUploadUserServiceDataByExcelResponse> bulkUploadUserServiceDataByExcel(
																	@RequestParam MultipartFile bulkUploadUserServiceDataExcelFile,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetServiceController - Inside Excel For Bulk Upload method");

		ResponseDTO<BulkUploadUserServiceDataByExcelResponse> responseDTO = new ResponseDTO<BulkUploadUserServiceDataByExcelResponse>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.bulkUploadUserServiceDataByExcel(communityId,languageId, bulkUploadUserServiceDataExcelFile, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_INSERT_EXCEL_DATA_FOR_BULK_UPLOAD);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getUserwiseAndCaseWiseCount")
	ResponseDTO<List<BasicDBObject>> getUserwiseAndCaseWiseCount(@RequestBody GetUserwiseAndCaseWiseCount req,HttpServletResponse httpServletResponse)
	{

		 ResponseDTO< List<BasicDBObject>> responseDTO = new ResponseDTO();

		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getCasesCountService(req.getCommunityId(),req.getServiceId()));
			responseDTO.setMessage("CasesCountIndicatorService");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getServiceForCascadeOfCare")
	public ResponseDTO<ServiceForCascadeOfCareResponse> getServiceForCascadeOfCare(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody ServiceForCascadeOfCareRequest serviceForCascadeOfCareRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<ServiceForCascadeOfCareResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getServiceForCascadeOfCare(serviceForCascadeOfCareRequest, userDTO));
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

	@PostMapping("/getPdfOneImpactJson")
	ResponseDTO<Map<String,Object>> getPdfOneImpact(@RequestBody GetPDFOneImpact pdfRequest,HttpServletResponse httpServletResponse)
	{

		 ResponseDTO<Map<String,Object>> responseDTO = new ResponseDTO();

		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getPdfOneImpact(pdfRequest));
			responseDTO.setMessage("PDF JSON Retrieved");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}

	@PostMapping("/getPathwayChartDataForService")
	public ResponseDTO<GetPathwayChartDataForServiceResponse> getPathwayChartDataForService(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetSurveyController - Inside getSurveyAnalyticsData method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetPathwayChartDataForServiceResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getPathwayChartDataForService(getPathwayChartDataForServiceRequest, userDTO));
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
	
	@PostMapping("/topTenUsersWhoRaisedCase")
	public ResponseDTO<TopTenUsersWhoRaisedCaseResponse> topTenUsersWhoRaisedCase(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody TopTenUsersWhoRaisedCaseRequest topTenUsersWhoRaisedCaseRequest, HttpServletResponse httpServletResponse) {

		logger.info("CaseSetServiceController - Inside topTenUsersWhoRaisedCase method");
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<TopTenUsersWhoRaisedCaseResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.topTenUsersWhoRaisedCase(topTenUsersWhoRaisedCaseRequest, userDTO));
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
	
	@PostMapping("/removePdfOneImpactCache")
	public ResponseDTO<String> removePdfOneImpactCache(HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside removeServiceCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.removePdfOneImpactCache());
					responseDTO.setMessage("PDF OneImpact Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	
	@PostMapping("/getServiceUserDataChannelWise")
	public ResponseDTO<GetServiceUserDataChannelWiseResponse> getServiceUserDataChannelWise(@RequestBody GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceUserDataChannelWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetServiceUserDataChannelWiseResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getServiceUserDataChannelWise(getServiceUserDataChannelWiseRequest,userDTO));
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
	
	
	@PostMapping("/addUpdateIndicatorQuestionMapping")
	public ResponseDTO<String> addUpdateIndicatorQuestionMapping(@RequestBody AddUpdateIndicatorQuestionMappingRequest addUpdateIndicatorQuestionMappingRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addUpdateIndicatorQuestionMapping method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.addUpdateIndicatorQuestionMapping(addUpdateIndicatorQuestionMappingRequest,userDTO));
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
	
	@PostMapping("/getIndicatorQuestionMapping")
	public ResponseDTO<GetIndicatorQuestionMappingResponse> getIndicatorQuestionMapping(@RequestBody GetIndicatorQuestionMappingRequest getIndicatorQuestionMappingRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getIndicatorQuestionMapping method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetIndicatorQuestionMappingResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getIndicatorQuestionMapping(getIndicatorQuestionMappingRequest,userDTO));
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
	
	@PostMapping("/dataAggerationForCases")
	public ResponseDTO<String> dataAggerationForCases(@RequestBody DataAggregationForCasesRequest dataAggregationForCasesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside dataAggerationForCases method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.dataAggerationForCases(dataAggregationForCasesRequest,userDTO));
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
	
	
	@PostMapping("/addUpdateIndicatorMapping")
	public ResponseDTO<String> addUpdateIndicatorMapping(@RequestBody AddUpdateIndicatorMappingRequest addUpdateIndicatorMappingRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside addUpdateIndicatorForService method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.addUpdateIndicatorMapping(addUpdateIndicatorMappingRequest,userDTO));
			responseDTO.setMessage("Data Updated");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getMasterIndicatorMapping")
	public ResponseDTO<GetMasterIndicatorMappingResponse> getMasterIndicatorMapping(@RequestBody @Nullable GetMappingIndicatorRequest getMappingIndicatorRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getIndicatorQuestionMapping method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetMasterIndicatorMappingResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getMasterIndicatorMapping(userDTO,getMappingIndicatorRequest));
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
	
	
	@PostMapping("/getServiceIndicatorDataWithGlobalFilters")
	public ResponseDTO<GetServiceIndicatorDataWithGlobalFiltersResponse> getServiceIndicatorDataWithGlobalFilters(@RequestBody GlobalFiltersRequest globalFiltersRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceIndicatorDataWithGlobalFilters method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetServiceIndicatorDataWithGlobalFiltersResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getServiceIndicatorDataWithGlobalFilters(globalFiltersRequest,userDTO));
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
	
	
	@PostMapping("/getServiceQuestionsForAllLangugage")
	public ResponseDTO<GetServiceQuestionsForAllLangugageResponse> getServiceQuestionsForAllLangugage(@RequestBody GetServiceQuestionsForAllLangugageRequest getServiceQuestionsForAllLangugageRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceQuestionsForAllLangugage method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetServiceQuestionsForAllLangugageResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getServiceQuestionsForAllLangugage(getServiceQuestionsForAllLangugageRequest,userDTO));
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
	
	@PostMapping("serviceWisequestionWiseCount")
	public ResponseDTO<BasicDBObject> serviceWisequestionWiseCount(@RequestBody ServiceWisequestionWiseReq serviceWisequestionWiseReq,HttpServletResponse httpServletResponse)
	{
		logger.info("CaseSetController - Inside serviceWisequestionWiseCount method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<BasicDBObject> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.serviceWisequestionWiseCount(serviceWisequestionWiseReq.getCommunityId(),serviceWisequestionWiseReq.getServiceId(),serviceWisequestionWiseReq.getQuestionId(),serviceWisequestionWiseReq.getResponse()));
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

	@PostMapping("/getUserDataServiceChannelWise")
	public ResponseDTO<GetServiceUserDataChannelWiseResponse> getUserDataServiceChannelWise(@RequestBody GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getServiceUserDataChannelWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetServiceUserDataChannelWiseResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getUserDataServiceChannelWise(getServiceUserDataChannelWiseRequest,userDTO));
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
	
	

	@PostMapping("/getReportLineListData")
	public ResponseDTO<List<GetReportLineListDataResponse>> getReportLineListData(@RequestBody GetReportLineListDataRequest getReportLineListDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getReportLineListData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<List<GetReportLineListDataResponse>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getReportLineListData(getReportLineListDataRequest,userDTO));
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

			
	@PostMapping(value="/bulkServiceLaporTB", consumes = {"multipart/form-data"})
	public ResponseDTO<String> bulkSurveyUNAIDS(@RequestParam MultipartFile file,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	@RequestParam Long serviceId,
								
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetSurveyController - Inside bulkSurveyUNAIDSe method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.bulkServiceLaporTB(communityId,languageId, file,serviceId,userDTO));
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
	
	
	
	@PostMapping("/ReportLineListExcelGeneration")
	public ResponseDTO<ReportLineListExcelGenerationResponse> reportLineListExcelGeneration(@RequestBody ReportLineListExcelGenerationRequest reportLineListExcelGenerationRequest,HttpServletRequest request,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetServiceController - Inside reportExcelGeneration method");

		ResponseDTO<ReportLineListExcelGenerationResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			String contextPath=request.getSession().getServletContext().getRealPath("/");
			responseDTO.setData(caseSetService.reportLineListExcelGeneration(reportLineListExcelGenerationRequest, userDTO));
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
	
	
	@PostMapping("/getDistrictLineListData")
	public ResponseDTO<List<GetDistrictLineListDataResponse>> getDistrictLineListData(@RequestBody GetDistrictLineListDataRequest getDistrictLineListDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside getDistrictLineListData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<List<GetDistrictLineListDataResponse>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.getDistrictLineListData(getDistrictLineListDataRequest,userDTO));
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

	
	
	@PostMapping(value="/bulkServiceNephawn", consumes = {"multipart/form-data"})
	public ResponseDTO<String> bulkServiceNephawn(@RequestParam MultipartFile file,
																	@RequestParam String communityId,
																	@RequestParam("langaugeId") Long languageId,
																	@RequestParam(required = false) Long serviceId,
																	@RequestParam(required = false) String dataSourceId,
																	@RequestParam(required = false) Long surveyId,
																	@RequestParam(required = false) List<Long> sectionId,
																	HttpServletResponse httpServletResponse) throws Exception {
		logger.info("CaseSetSurveyController - Inside bulkServiceNephawn method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		
		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(caseSetService.bulkServiceNephawn(communityId,languageId, file,serviceId,userDTO,dataSourceId, surveyId,sectionId));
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
	
	@PostMapping("/showDropdownFlag")
	public ResponseDTO<ShowDropdownFlagResponse> showDropdownFlag(@RequestBody @Valid ShowDropdownFlagRequest showDropdownFlagRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<ShowDropdownFlagResponse> responseDTO = new ResponseDTO<ShowDropdownFlagResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.showDropdownFlag(showDropdownFlagRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_SHOWDROPDOWNFLAG);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/healthWorkerCaseStatusCount")
	public ResponseDTO<Collection<HealthWorkerCaseStatusCountResponse>> healthWorkerCaseStatusCount(@RequestBody @Valid HealthWorkerCaseStatusCountRequest healthWorkerCaseStatusCountRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside showDropdownFlag method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Collection<HealthWorkerCaseStatusCountResponse>> responseDTO = new ResponseDTO<Collection<HealthWorkerCaseStatusCountResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.healthWorkerCaseStatusCount(healthWorkerCaseStatusCountRequest,userDTO));
					responseDTO.setMessage(AppMessages.MSG_SERVICE_ADDED);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
	@PostMapping("/healthWorkerUserStatusCount")
	public ResponseDTO<Collection<HealthWorkerUserStatusCountResponse>> healthWorkerUserStatusCount(@RequestBody @Valid HealthWorkerUserCountRequest healthWorkerUserCountRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside healthWorkerUserStatusCount method");
		
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<Collection<HealthWorkerUserStatusCountResponse>> responseDTO = new ResponseDTO<Collection<HealthWorkerUserStatusCountResponse>>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(caseSetService.healthWorkerUserStatusCount(healthWorkerUserCountRequest,userDTO));
					responseDTO.setMessage("Data retrive successfully.");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}

	@PostMapping("/downloadQuestionExcel/")
	public ResponseEntity<String> downloadQuestionExcel(@RequestBody @Valid ExcelGenerationRequest excelGenerationRequest){
		if (Objects.nonNull(excelGenerationRequest.getServiceId())){
			byte[] bytes = caseSetService.generateQuestionExcel(excelGenerationRequest);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentDispositionFormData("attachment", "laport-sample-file.xlsx");
			String base64File = "";
			base64File = Base64.getEncoder().encodeToString(bytes);
			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.headers(headers).body(base64File);
		} else if (Objects.nonNull(excelGenerationRequest.getSurveyId())) {
			SurveyExcelGenerationRequest surveyExcelGenerationRequest = new SurveyExcelGenerationRequest();
			surveyExcelGenerationRequest.setCommunityId(excelGenerationRequest.getCommunityId());
			surveyExcelGenerationRequest.setLanguageId(excelGenerationRequest.getLanguageId());
			surveyExcelGenerationRequest.setSurveyId(excelGenerationRequest.getSurveyId());
			surveyExcelGenerationRequest.setSectionIds(excelGenerationRequest.getSectionIds());
			byte[] bytes = surveyService.downloadSurveyQuestionExcel(surveyExcelGenerationRequest);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
			headers.setContentDispositionFormData("attachment", "SurveyQuestion.xlsx");
			headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

			String base64File = "";
			base64File = Base64.getEncoder().encodeToString(bytes);
			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.headers(headers).body(base64File);
		} else {
			return ResponseEntity.badRequest()
					.body("Parameter is missing");
		}

	}
	
	
	@PostMapping("/getCaseDatafromFirebase")
	public Map<String, List<Object>> getCaseDataGsonfromFirebase(
			@RequestBody GetCaseDatafromFirebaseRequest getCaseDatafromFirebaseRequest) {

		logger.info("CaseSetServiceController - Inside getCaseDatafromFirebase method");

		int httpStatusCode;

		try {
			Map<String, List<Object>> caseData = caseSetService.getCaseDatafromFirebase(getCaseDatafromFirebaseRequest);
			httpStatusCode = HttpStatus.OK.value();

			return caseData;
		} catch (Exception e) {
			logger.error("Error retrieving case data from Firebase: {}", e.getMessage(), e);
			httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
			return null;
		}
	}
	 
	 

	
	
	
	@PostMapping("/caseChatDataExcel")
	public ResponseEntity<byte[]> caseChatDataExcel(@RequestBody CaseChatDataExcelRequest caseChatDataExcelRequest) {
	    byte[] excelBytes = caseSetService.caseChatDataExcel(caseChatDataExcelRequest);

	    if (excelBytes != null) {
	        String fileName = "CaseChatData_" + caseChatDataExcelRequest.getCaseId() + ".xlsx";
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
	        headers.setContentDispositionFormData("attachment", fileName);

	        return ResponseEntity.ok()
	                .headers(headers)
	                .body(excelBytes);
	    } else {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
	    }
	}

	
	
	
	@PostMapping("/sendProvinceDistrictMismatchAlert")
	public ResponseDTO<String> sendProvinceDistrictMismatchAlert(HttpServletResponse httpServletResponse) {
	    logger.info("CaseSetServiceController - Inside sendProvinceDistrictMismatchAlert method");

	    ResponseDTO<String> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        String result = caseSetService.sendProvinceDistrictMismatchAlert();
	        responseDTO.setData(result);
	        responseDTO.setMessage("Alert sent successfully.");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        responseDTO.setMessage("Error sending alert: " + e.getMessage());
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}
	
	@PostMapping("/generateExcel")
	public ResponseEntity<FileSystemResource> generateExcel(
			@RequestBody @Valid ReportLineListExcelGenerationRequest request, HttpServletResponse httpServletResponse) {
		if ("Report".equalsIgnoreCase(request.getType())) {
			File directory = new File(reportlinelistpath);
			String filePath = (request.getRoleId() == null
					|| !masterCommunityRoleRepo.existsByCommunityIdAndId(request.getCommunityId(), request.getRoleId()))
							? reportlinelistpath + "/" + request.getCommunityId() + "_" + request.getLanguageId()
									+ ".xlsx"
							: reportlinelistpath + "/" + request.getCommunityId() + "_" + request.getLanguageId() + "_"
									+ request.getRoleId() + ".xlsx";

			File file = new File(filePath);

			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Disposition", "attachment; filename=" + "Report" + "_" + file.getName());
			headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

			return new ResponseEntity<>(new FileSystemResource(file), headers, HttpStatus.OK);
		} else {

			File directory = new File(communitylinelistpath);
			String filePath = (request.getRoleId() != null
					&& masterCommunityRoleRepo.existsByCommunityIdAndId(request.getCommunityId(), request.getRoleId()))
							? communitylinelistpath + "/" + request.getCommunityId() + "-"
									+ String.valueOf(request.getLanguageId()) + "-" + request.getRoleId() + ".xlsx"
							: communitylinelistpath + "/" + request.getCommunityId() + "-"
									+ String.valueOf(request.getLanguageId()) + ".xlsx";
			File file = new File(filePath);

			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Disposition", "attachment; filename=" + "User" + "_" + file.getName());
			headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

			return new ResponseEntity<>(new FileSystemResource(file), headers, HttpStatus.OK);
		}
	}
	
	@PostMapping("/serviceExcelGenerationForAMR")
	public ResponseDTO<ServiceExcelGenerationResponse> serviceExcelGenerationForAMR(@RequestBody GetServiceExcelGenerationRequest getServiceExcelGenerationRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside migrateUserServiceDataForOverViewProgramDashboardData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<ServiceExcelGenerationResponse> responseDTO = new ResponseDTO<ServiceExcelGenerationResponse>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(caseSetService.serviceExcelGenerationForAMR(getServiceExcelGenerationRequest,userDTO));
					responseDTO.setMessage("Data Successfully");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
		}
	
	@PostMapping("/dependentQuestionResponse")
	public ResponseDTO<List<Map>> getResponses(@RequestBody AddCaseForServiceRequest getDependentQuestionResponse,HttpServletResponse httpServletResponse) {
		ResponseDTO<List<Map>> responseDTO = new ResponseDTO<>();
        
        int httpStatusCode;
	    try {
	    	
	        responseDTO.setData(caseSetService.getQuestionResponses(getDependentQuestionResponse));
			responseDTO.setMessage("Dependent Question Response retrieved successfully.");
			httpStatusCode = HttpStatus.OK.value();
	        
	    } catch (Exception e) {
	    	responseDTO.setMessage("Error while checking in user: " + e.getMessage());
	    	httpStatusCode = HttpStatus.BAD_REQUEST.value();
//	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while checking in user: " + e.getMessage());
	    }
	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);
	    return responseDTO;
	}
	
}
	
