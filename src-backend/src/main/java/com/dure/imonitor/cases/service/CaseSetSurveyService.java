package com.dure.imonitor.cases.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;


public interface CaseSetSurveyService {

	AddCaseSetForSurveyResponse addCaseSetForSurvey(AddCaseSetSurveyRequest addCaseSetSurveyRequest, UserDTO userDTO);

	List<GetCaseSetSurveyByCommunityIdResponse> getCaseSetForSurveyByCommunityId(
			GetCaseSetSurveyByCommunityIdRequest getCaseSetSurveyByCommunityIdRequest, UserDTO userDTO);

	List<GetCaseSetSurveyByUserIdResponse> getCaseSetForSurveyByUserId(
			GetCaseSetSurveyByUserIdRequest getCaseSetSurveyByUserIdRequest, UserDTO userDTO);

	GetCaseSetSurveyDetailsResponse getCaseSetSurveyDetails(
			GetCaseSetSurveyDetailsRequest getCaseSetSurveyDetailsRequest, UserDTO userDTO);

	GetDashboardStatsForSurveyResponse getDashboardStats(
			GetDashboardStatsForSurveyRequest getDashboardStatsForSurveyRequest, UserDTO userDTO);

	List<GraphStatsForCaseSetSurveyResponse> getGraphStats(
			GraphStatsForCaseSetSurveyRequest graphStatsForCaseSetSurveyRequest, UserDTO userDTO);


	List<GetSurveyDashboardUsingCommunityIdRequest> getSurveyDashboardUsingCommunityId(String communityId,
			UserDTO userDTO);

	JSONArray getDashboardChartInfoUsingCommunityId(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest, UserDTO userDTO);

	Optional<CaseSetSurvey> getCaseSetSurveyById(Long id);
	
	List<CaseSetSurvey> getCaseListbyCaseId(Long id);

	CaseSetSurvey create(CaseSetSurvey survey);

	//List<CaseSetSurvey> getCaseSetSurveyBySurveyType(String surveyType);

	List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityId(
			GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest, UserDTO userDTO);
//	Optional<CaseSetSurvey> getCaseSetSurveyByFromNumber(String fromNumber, String surveyFrom, String surveyType);
	
	void SaveAll(List<CaseSetSurvey> surveys);

//	Optional<CaseSetSurvey> getCaseSetSurveyByFromNumber(String fromNumber, String surveyType);

	List<SurveyDependentQuestions> getSurveyDependentQuestionsByQuestionId(Long questionId, Long language);

	List<CaseSetSurvey> getCaseSetSurveyBySurveyTypeAndCommunityDetails(TwilioRequestResponse requestResponse);

	List<CaseSetSurvey> getCaseSetSurveyByFromNumber(String fromNumber, String surveyType, String surveyStatus);

	Optional<MasterSurvey> getMasterSurveyById(Long surveyId, Long languageId);

	String addCaseSetForSurveyWithMultipleSections(
			AddCaseSetForSurveyWithMultipleSectionsRequest addCaseSetForSurveyWithMultipleSectionsRequest,
			UserDTO userDTO);

	List<IndicatorResponse> getDashboardChartInfoUsingCommunity(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest, UserDTO userDTO);


	Optional<CaseSetSurvey> getCaseSetSurveyByCommunityFromNumber(String communityId, Long sectionId, Long surveyId,
			Long languageId, String fromNumber, String type, String status);
	
	//List<MasterSurvey> getmasterSurveysByCommunityId(String communityId);
	
	GetSurveyAnalysisByChannelTypeResponse getSurveyAnalysisByChannelType(
			GetSurveyAnalysisByChannelTypeRequest getSurveyAnalysisByChannelTypeRequest, UserDTO userDTO);

	List<CaseSetSurvey> getCaseSetSurveyByFromNumberUsingLanguageId(String phoneNumber, String string, String string2,
			TwilioRequestResponse twilioRequest);


	List<MasterSurvey> getmasterSurveysByCommunityId(String communityId, Long langaugeId);

	JSONArray getDashboardChartInfoUsingCommunityIdWithGlobalFilters(
			GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdWithGlobalFilters(
			GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO);

	String bulkCasesRaises(String communityId, Long languageId, MultipartFile file, String questionIds, String questionDependentQuestionFlag, Long surveyId, Long sectionId,Boolean healthWorkerFlag, UserDTO userDTO);

	Boolean getSurveyScoreFlagForCommunitys(GetSurveyScoreFlagForCommunityRequest getSurveyScoreFlagForCommunityRequest,
			UserDTO userDTO);

	void removeDataFromCache();

	String removeSurveyCache();

	List<Long> updateAgeService();

	

	SurveyExcelGenerationResponse surveyExcelGeneration(SurveyExcelGenerationRequest surveyExcelGenerationRequest, UserDTO userDTO);

	List<SurveyDependentQuestions> getSurveySectionDependentQuestionsByQuestionId(Long questionId, Long languageId);

	CaseSetSurvey getExistingData(Long surveyId, TwilioRequestResponse twilioRequest);

	SurveyDependentQuestions getSurveySectionSubQuestionId(Long surveySectionQuestionId, String valueOf,
			Long languageId,Long dependentSubQuestionId);

	String dumpSurveyIndicatorDataUsingCommunityId(
			DumpSurveyIndicatorDataUsingCommunityIdRequest dumpSurveyIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO);

	SurveyIndicatorDataResponse getSurveyIndicatorData(SurveyIndicatorDataRequest surveyIndicatorDataRequest,
			UserDTO userDTO);

	String addCaseSetForSurveyMUltipleSections(
			List<AddCaseSetSurveyRequest> addCaseSetSurveyRequest, UserDTO userDTO);

	void scheduledExcelgeneration();


	String bulkSurveyUNAIDS(String communityId, Long languageId, MultipartFile file, Long surveyId, Long sectionId,
			Boolean healthWorkerFlag, Long healthWorkerId, UserDTO userDTO);

	SurveyAnalyticsDataResponse getSurveyAnalyticsData(SurveyAnalyticsDataRequest surveyAnalyticsDataRequest,
			UserDTO userDTO);


	GetSurveyIndicatorUNAIDSDataResponse getSurveyIndicatorUNAIDSData(
			GetSurveyIndicatorUNAIDSDataRequest getSurveyIndicatorUNAIDSDataRequest, UserDTO userDTO);

	String editCaseSetForSurvey(EditCaseSetSurveyRequest addCaseSetSurveyRequest, UserDTO userDTO);

	GetUNAIDSFacilityScoreDataResponse getUNAIDSFacilityScoreData(
			GetUNAIDSFacilityScoreDataRequest getUNAIDSFacilityScoreDataRequest, UserDTO userDTO);

	String dataAggerationForSurveys(DataAggregationForSurveysRequest dataAggregationForSurveysRequest, UserDTO userDTO);

	Map<String, String> surveyUploadExcel(String communityId, Long languageId, MultipartFile bulkUploadExcelFile,
			UserDTO userDTO);

	GetSurveyQuestionsDataGenderWiseResponse getSurveyQuestionsDataGenderWise(
			GetSurveyQuestionsDataGenderWiseRequest getSurveyQuestionsDataGenderWiseRequest, UserDTO userDTO);

	GetSurveyIndicatorDataWithGlobalFiltersResponse getSurveyIndicatorDataWithGlobalFilters(
			GetSurveyIndicatorDataWithGlobalFiltersRequest getSurveyIndicatorDataWithGlobalFiltersRequest,
			UserDTO userDTO);

	List<GetTreatmentAdherenceSurveyDataResponse> getTreatmentAdherenceSurveyData(
			GetTreatmentAdherenceSurveyDataResponseRequest getTreatmentAdherenceSurveyDataResponseRequest,
			UserDTO userDTO);

	GetTreatmentAdherenceTrendChartDataResponse getTreatmentAdherenceTrendChartData(
			GetTreatmentAdherenceTrendChartDataRequest getTreatmentAdherenceTrendChartDataRequest, UserDTO userDTO);

	GetParentChildQuestionIdsResponse getParentChildQuestionIds(
			GetParentChildQuestionIdsRequest getParentChildQuestionIdsRequest, UserDTO userDTO);

	String dumpATMKneyaNearmeIdDetails(DumpATMKneyaNearmeIdDetailsRequest dumpATMKneyaNearmeIdDetailsRequest,
			UserDTO userDTO);

	List<AssistedUserSurveyCountResponse> assistedUserRaisedSurveyCount(
			@Valid AssistedUserSurveyCountRequest assistedUserSurveyCountRequest, UserDTO userDTO);

	AssistedExcelGenerationResponse assistedUserSurveyExcelGeneration(
			AssistedExcelGenerationRequest assistedExcelGenerationRequest, UserDTO userDTO);

	String updateSurveyFromDashboard(UpdateSurveyFromDashboardRequest updateSurveyFromDashboardRequest,
			UserDTO userDTO);

	CountOfHealthWorkerIdsBySurveyIdResponse countOfHealthWorkerIdsBySurveyId(
			CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest, UserDTO userDTO);

	String syncSurveyExcelGeneration(String communityId, Boolean hardReload,Long roleId,Long surveyId) throws JsonProcessingException;

	SurveyExcelGenerationResponse updateSurveyExcelGeneration(SurveyExcelGenerationRequest surveyExcelGenerationRequest,
			UserDTO userDTO);
	
	GetParentChildQuestionIdsResponse getParentChildQuestionIdsSectionWise(
			GetParentChildQuestionIdsRequest getParentChildQuestionIdsRequest, UserDTO userDTO);

	Map<String, Long> globalSurveyCounters(
			CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest, UserDTO userDTO);

	GetAvailabilityofTBDrugsResponse getAvailabilityofTBDrugs(
			GetAvailabilityofTBDrugsRequest getAvailabilityofTBDrugsRequest, UserDTO userDTO);
	
	GetNewIndicatorsForStigmaSurveyResponse getNewIndicatorsForStigmaSurvey(
			GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest, UserDTO userDTO);

	GetNewIndicatorsForStigmaSurveyResponse getIndicatorsCountForChildHoodTBSurvey(
			GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest, UserDTO userDTO);


	


	List<SurveyBasicDetailsResponseDTO> getSurveyBasicDetails(SurveyBasicDetailsRequest surveyBasicDetailsRequest);

	List<String> getHospitalSelected(SurveyAnalyticsDataRequest getHospitalSelected, UserDTO userDTO);
	
	SurveyGroupedResponse getGroupedSurveyDataWithStatus(SurveyAnalyticsDataRequest surveyAnalyticsDataRequest);

	String changeCaseStatusForService(ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest,
			UserDTO userDTO);
}
