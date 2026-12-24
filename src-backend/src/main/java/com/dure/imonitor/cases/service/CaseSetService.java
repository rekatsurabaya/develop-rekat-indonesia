package com.dure.imonitor.cases.service;


import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
import com.dure.imonitor.cases.request.GraphStatsForCaseSetServiceRequest;
import com.dure.imonitor.cases.request.HealthWorkerCaseStatusCountRequest;
import com.dure.imonitor.cases.request.HealthWorkerUserCountRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataForOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.MigrateUserServiceDataToOverViewProgramDashboardDataRequest;
import com.dure.imonitor.cases.request.RegistrationQuestionFilterRequest;
import com.dure.imonitor.cases.request.ReportLineListExcelGenerationRequest;
import com.dure.imonitor.cases.request.ServiceAnalyticsDataRequest;
import com.dure.imonitor.cases.request.ServiceForCascadeOfCareRequest;
import com.dure.imonitor.cases.request.ServiceIndicatorDataRequest;
import com.dure.imonitor.cases.request.ShowDropdownFlagRequest;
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
import com.dure.imonitor.cases.service.response.CaseDetailsForServiceResponse;
import com.dure.imonitor.community.request.GlobalFiltersRequest;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;

public interface CaseSetService {
	//mycode
	CaseSetForService updateCaseSetForService(UpdateCaseSetForServiceRequest updateCaseSetForServiceRequest);

	CaseSetForService addCaseForService(AddCaseForServiceRequest addCaseForServiceRequest, UserDTO userDTO);

	GetCaseListForServiceResponse getCaseListForService(GetCaseListForServiceRequest getCaseListForServiceRequest, UserDTO userDTO);

	CaseDetailsForServiceResponse getCaseDetailsForService(GetCaseDetailsForServiceRequest getCaseDetailsForServiceRequest, UserDTO userDTO);

	GetCaseListForInboxResponse getCaseListForInbox(GetCaseListForServiceRequest getCaseListForServiceRequest,
			UserDTO userDTO);

	GetDashboardStatsForServiceResponse getDashboardStatsForCaseSetService(GetDashboardStatsForServiceRequest getDashboardStatsForServiceRequest, UserDTO userDTO);

	List<GraphStatsForCaseSetServiceResponse> getGraphStatsForCaseSetServiceResponse(GraphStatsForCaseSetServiceRequest graphStatsForCaseSetServiceRequest, UserDTO userDTO);
	

	DownloadPdfReportResponse downloadPdfReportByCaseId(DownloadPdfReportRequest downloadPdfReportRequest, UserDTO userDTO);
	

	String changeCaseStatusForService(ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest, UserDTO userDTO);

	CasesAndUserResposeForMap getCaseListForMap(GetCaseListForServiceRequest getCaseListForServiceRequest,
			UserDTO userDTO);

	List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityId(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest, UserDTO userDTO);
	
	List<GetServiceInfoForDashboardUsingCommunityIdResponse>getServiceInfoForDashboardUsingCommunityId(
			GetServiceInfoForDashboardUsingCommunityIdRequest getServiceInfoForDashboardUsingCommunityIdRequest, UserDTO userDTO);

	List<GetApplicantDetailsByServiceId> getApplicantDetailsByServiceId(
			GetApplicantByServiceRequest getApplicantByServiceRequest, UserDTO userDTO);

	JSONArray getFilerByLocationForCommunityId(
			GetFilterByLocationForCommunityRequest getFilterByLocationForCommunityRequest, UserDTO userDTO);

	RegistrationQuestionFilterResponse registrationQuestionFilterList(
			RegistrationQuestionFilterRequest registrationQuestionFilterRequest, UserDTO userDTO);

	String deleteCaseSetService(DeleteCaseSetServiceRequest deleteCaseSetServiceRequest, UserDTO userDTO);

	JSONArray getDashboardChartInfoForServiceUsingCommunityId(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoForServiceUsingCommunityIdRequest,
			UserDTO userDTO);
	Optional<CaseSetForService> getCaseSetServiceByFromNumber(String fromNumber, String serviceFrom,
			String serviceType);

	CaseSetForService create(CaseSetForService survey);

	Optional<CaseSetForService> getCaseSetServiceByFromNumber(String fromNumber, String serviceType);

	void SaveAll(List<CaseSetForService> surveys);

	String addCommunityCaseSupport(AddCommunityCaseSupportRequest addCommunityCaseSupport, UserDTO userDTO);

	List<CommunityCaseSupport> getCommunityCaseReport(GetCommunityCaseReportRequest getCommunityCaseReportRequest, UserDTO userDTO);


	Optional<CaseSetForService> getCaseSetServiceById(long parseLong);

	List<GetCaseListForDashboardResponse> getCaseListForDashboard(GetCaseListForDashboardRequest getCaseListForDashboardRequest,
			UserDTO userDTO);

//	List<GetCaseListUsingStatusForDashboardResponse> getCaseListUsingStatusForDashboard(
//			GetCaseListUsingStatusForDashboardRequest getCaseListUsingStatusForDashboardRequest, UserDTO userDTO);
	
	List<IndicatorResponse> getDashboardChartInfoUsingCommunity(
			GetDashboardChartInfoForServiceUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			UserDTO userDTO);
	
	GetSupportAnalysisByCommunityIdResponse getServiceSupportAnalysisByCommunityId(
			GetServiceAnalysisByCommunityIdRequest getServiceAnalysisByCommunityIdRequest, UserDTO userDTO);

	String bulkCaseForService(BulkCaseForServiceRequest bulkCaseForServiceRequest, UserDTO userDTO);

	String assignResponderToCaseId(AssignResponderToCaseIdRequest assignResponderToCaseIdRequest, UserDTO userDTO);

	MapStatsDashboardResponse getMapStatsForDashboard(String communityId, Long serviceId, Long questionId);

	GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistration(
			GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest, UserDTO userDTO);

	
	GetServiceAnalysisByChannelTypeResponse getServiceAnalysisByChannelTypeResponse(
			GetServiceAnalysisByChannelTypeRequest getServiceAnalysisByChannelTypeRequest, UserDTO userDTO);

	DownloadPdfReportByUserIdResponse downloadPdfReportByUserId(
			DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest, UserDTO userDTO);
	
	String addCaseStatusForCommunity(AddCaseStatusForCommunityRequest addCaseStatusForCommunityRequest,  UserDTO userDTO);
	
	CommunityCaseStatus getCaseStatusesForCommunity(GetCaseStatusesForCommunityRequest getCaseStatusForCommunityRequest,UserDTO userDTO);

	DownloadCasePdfReportByFacilityIdResponse downloadCasePdfReportByFacilityId(
			DownloadCasePdfReportByFacilityIdRequest downloadCasePdfReportByFacilityIdRequest, UserDTO userDTO);
	
	String updateDependentQuestionResponse(UpdateDependentQuestionResponseRequest updateDependentQuestionResponseRequest,UserDTO userDTO);
	
	String updateLocationDetails(UpdateLocationDetailsRequest updateLocationDetailsRequest,UserDTO userDTO);

	String updateUserDetails(UpdateUserDetailsRequest updateUserDetailsRequest, UserDTO userDTO);

	String updateAnalyticsDataAsPerStatus(UpdateAnalyticsDataAsPerStatusRequest updateAnalyticsDataAsPerStatusRequest,
			UserDTO userDTO);


	List<CaseSetForService> getCaseSetServiceByFromNumberUsingLanguageId(String phoneNumber, String channel,
			String string, TwilioRequestResponse twilioRequest);

	Optional<MasterService> getMasterServiceById(Long serviceId, Long languageId);

	List<ServiceQuestions> getServiceQuestionsByService(String communityId, Long serviceId, Long languageId);

	List<ServiceDependentQuestions> getServiceDependentQuestionsByQuestionId(Long serviceQuestionId, Long languageId);

	List<ServiceQuestions> getServiceQuestionsByServiceQuestionId(String communityId, Long serviceId,
			Long serviceQuestionId, Long language);

	CaseSetForService getExistingData(Long serviceId,TwilioRequestResponse twilioRequest);

	List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdWithGlobalFilters(
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO,Set<Long> thematicQuestionIds,String selectedOption);

	List<GetServiceAnalysisByCommunityIdResponse> getServiceAnalysisByCommunityIdWithGlobalFilters(
		    GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest request,
		    UserDTO userDTO
		);

	
	GetCasesInfoByUserRegistrationResponse getCasesInfoByUserRegistrationWithGlobalFilters(
			GetCasesInfoByUserRegistrationWithGlobalFiltersRequest getCasesInfoByUserRegistrationWithGlobalFiltersRequest,
			UserDTO userDTO);

	GetCaseListForInboxResponse getCaseListForInboxWithGlobalFilters(
			GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest,
			UserDTO userDTO);

	JSONArray getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFilters(
			GetDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoForServiceUsingCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	GetGraphStatsCountUserWiseResponse getGraphStatsCountUserWise(
			GetGraphStatsCountUserWiseRequest getGraphStatsCountUserWiseRequest, UserDTO userDTO);

	Integer getServiceAnalysisDataSize(
			GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest getServiceAnalysisByCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	void removeDataFromCache();

	String migrateUserServiceDataForOverViewProgramDashboardData(
			MigrateUserServiceDataForOverViewProgramDashboardDataRequest migrateUserServiceDataForOverViewProgramDashboardDataRequest,
			UserDTO userDTO);

	String migrateUserServiceDataToOverViewProgramDashboardData(
			MigrateUserServiceDataToOverViewProgramDashboardDataRequest migrateUserServiceDataToOverViewProgramDashboardDataRequest,
			UserDTO userDTO);

	GetServiceDataByUserRegistrationQuestionResponse getServiceDataByUserRegistrationQuestion(
			GetServiceDataByUserRegistrationQuestionRequest getServiceDataByUserRegistrationQuestionRequest,
			UserDTO userDTO);


	String removeServiceCache();


	ServiceExcelGenerationResponse serviceExcelGeneration(GetServiceExcelGenerationRequest getServiceExcelGenerationRequest, UserDTO userDTO);


	String dumpServiceIndicatorDataUsingCommunityId(
			DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO);


	ServiceIndicatorDataResponse getServiceIndicatorData(ServiceIndicatorDataRequest serviceIndicatorDataRequest,
			UserDTO userDTO);

	ServiceDependentQuestions getServiceSubQuestionId(Long serviceQuestionId, String valueOf, Long languageId,Long dependentSubQuestionId);

	void scheduledExcelgeneration();

	GetParentChildQuestionDataResponse getParentChildQuestionData(
			GetParentChildQuestionDataRequest getParentChildQuestionDataRequest, UserDTO userDTO);

	ServiceAnalyticsDataResponse getServiceAnalyticsData(ServiceAnalyticsDataRequest surveyAnalyticsDataRequest,
			UserDTO userDTO);

	DownloadExcelForBulkUploadResponse downloadExcelForBulkUpload(
			DownloadExcelForBulkUploadRequest downloadExcelForBulkUploadRequest, UserDTO userDTO);

	UploadExcelForBulkUploadResponse uploadExcelForBulkUpload(String communityId, Long languageId,
			MultipartFile bulkUploadExcelFile, UserDTO userDTO);

	BulkUploadUserServiceDataByExcelResponse bulkUploadUserServiceDataByExcel(String communityId, Long languageId,
			MultipartFile bulkUploadUserServiceDataExcelFile, UserDTO userDTO);

	List<BasicDBObject> getCasesCountService(String communityId, Long serviceId);

	ServiceForCascadeOfCareResponse getServiceForCascadeOfCare(
			ServiceForCascadeOfCareRequest serviceForCascadeOfCareRequest, UserDTO userDTO);


	GetPathwayChartDataForServiceResponse getPathwayChartDataForService(
			GetPathwayChartDataForServiceRequest getPathwayChartDataForServiceRequest, UserDTO userDTO);

	Map<String,Object> getPdfOneImpact(GetPDFOneImpact pdfRequest);

	TopTenUsersWhoRaisedCaseResponse topTenUsersWhoRaisedCase(
			TopTenUsersWhoRaisedCaseRequest topTenUsersWhoRaisedCaseRequest, UserDTO userDTO);

	String removePdfOneImpactCache();

	GetServiceUserDataChannelWiseResponse getServiceUserDataChannelWise(
			GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest, UserDTO userDTO);

	String addUpdateIndicatorQuestionMapping(
			AddUpdateIndicatorQuestionMappingRequest addUpdateIndicatorQuestionMappingRequest, UserDTO userDTO);

	GetIndicatorQuestionMappingResponse getIndicatorQuestionMapping(
			GetIndicatorQuestionMappingRequest getIndicatorQuestionMappingRequest, UserDTO userDTO);

	String dataAggerationForCases(DataAggregationForCasesRequest dataAggregationForCasesRequest, UserDTO userDTO);

	String addUpdateIndicatorMapping(AddUpdateIndicatorMappingRequest addUpdateIndicatorMappingRequest,
			UserDTO userDTO);

	GetMasterIndicatorMappingResponse getMasterIndicatorMapping(UserDTO userDTO,GetMappingIndicatorRequest getMappingIndicatorRequest);

	GetServiceIndicatorDataWithGlobalFiltersResponse getServiceIndicatorDataWithGlobalFilters(GlobalFiltersRequest globalFiltersRequest,UserDTO userDTO);

	GetServiceQuestionsForAllLangugageResponse getServiceQuestionsForAllLangugage(
			GetServiceQuestionsForAllLangugageRequest getServiceQuestionsForAllLangugageRequest, UserDTO userDTO);

	BasicDBObject serviceWisequestionWiseCount(String communityId, Long serviceId, Long questionId, List<String> res);

	
	GetServiceUserDataChannelWiseResponse getUserDataServiceChannelWise(
			GetServiceUserDataChannelWiseRequest getServiceUserDataChannelWiseRequest, UserDTO userDTO);


	List<GetReportLineListDataResponse> getReportLineListData(
			GetReportLineListDataRequest getReportLineListDataRequest, UserDTO userDTO);

	String bulkServiceLaporTB(String communityId, Long languageId, MultipartFile file, Long serviceId, UserDTO userDTO);

	ReportLineListExcelGenerationResponse reportLineListExcelGeneration(
			ReportLineListExcelGenerationRequest reportLineListExcelGenerationRequest, UserDTO userDTO);

	List<GetDistrictLineListDataResponse> getDistrictLineListData(
			GetDistrictLineListDataRequest getDistrictLineListDataRequest, UserDTO userDTO);

	String bulkServiceNephawn(String communityId, Long languageId, MultipartFile file, Long serviceId, UserDTO userDTO, String dataSourceId, Long surveyId,List<Long> sectionId);

	ShowDropdownFlagResponse showDropdownFlag(ShowDropdownFlagRequest showDropdownFlagRequest, UserDTO userDTO);

	Collection<HealthWorkerCaseStatusCountResponse> healthWorkerCaseStatusCount(
			@Valid HealthWorkerCaseStatusCountRequest healthWorkerCaseStatusCountRequest, UserDTO userDTO);

	CaseSetForService save(CaseSetForService caseSetForService);

	List<CaseSetForService> saveAll(List<CaseSetForService> caseSetForServices);

	byte[] generateQuestionExcel(ExcelGenerationRequest excelGenerationRequest);

	CaseMutliMediaDetailsForServiceResponse getCaseMultimediaDetailsForService(
			GetCaseMultimediaDetailsForService getCaseMultimediaDetailsForServiceRequest, UserDTO userDTO);

	Map<String, List<Object>> getCaseDatafromFirebase(GetCaseDatafromFirebaseRequest getCaseDatafromFirebaseRequest
			);

	byte[] caseChatDataExcel(CaseChatDataExcelRequest caseChatDataExcelRequest);


	String sendProvinceDistrictMismatchAlert() throws Exception;
	
	ServiceExcelGenerationResponse serviceExcelGenerationForAMR(
			GetServiceExcelGenerationRequest getServiceExcelGenerationRequest, UserDTO userDTO);

	Collection<HealthWorkerUserStatusCountResponse> healthWorkerUserStatusCount(
			@Valid HealthWorkerUserCountRequest healthWorkerUserCountRequest, UserDTO userDTO);

	List<Map> getQuestionResponses(AddCaseForServiceRequest getDependentQuestionResponse);
	
}
