package com.dure.imonitor.community.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.response.ServiceExcelGenerationResponse;
import com.dure.imonitor.community.controller.KioskLoginRequest;
import com.dure.imonitor.community.controller.request.AssistedModelLoginRequest;
import com.dure.imonitor.community.dto.AddServerConfigurationRequest;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.dto.CommunityBrandingDTO;
import com.dure.imonitor.community.dto.CommunityCategoryLinkingDTO;
import com.dure.imonitor.community.dto.CommunityConfigurationDTO;
import com.dure.imonitor.community.dto.CommunitySocialApiDTO;
import com.dure.imonitor.community.dto.CommunitySupportLinkingDTO;
import com.dure.imonitor.community.dto.CommunityTemplateLinkingDTO;
import com.dure.imonitor.community.dto.GeoLocation;
import com.dure.imonitor.community.dto.TranslationsDTO;
import com.dure.imonitor.community.model.AutomatedRemainder;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.model.CommunityProgramWise;
import com.dure.imonitor.community.model.CommunityProvince;
import com.dure.imonitor.community.model.CommunityRegion;
import com.dure.imonitor.community.model.CommunitySectionLinking;
import com.dure.imonitor.community.model.JiraConfiguration;
import com.dure.imonitor.community.model.MandE;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.StaticCount;
import com.dure.imonitor.community.model.UserLoggedActivity;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.request.AddAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.AddChannelsForCommunityIdRequest;
import com.dure.imonitor.community.request.AddCommunityProgramWiseRequest;
import com.dure.imonitor.community.request.AddCommunityProvinceRequest;
import com.dure.imonitor.community.request.AddCommunityRegionRequest;
import com.dure.imonitor.community.request.AddCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.AddConfigurationRequest;
import com.dure.imonitor.community.request.AddHybridLocationComponentRequest;
import com.dure.imonitor.community.request.AddLayoutDetailsRequest;
import com.dure.imonitor.community.request.AddProgramDataRequest;
import com.dure.imonitor.community.request.BroadcastNotificationsviaSocialMediaChannelsRequest;
import com.dure.imonitor.community.request.CloneCommunityDataRequest;
import com.dure.imonitor.community.request.CloningDataListByCommunityIdRequest;
import com.dure.imonitor.community.request.CommunityBrandingRequest;
import com.dure.imonitor.community.request.CommunityBrandingUpdateRequest;
import com.dure.imonitor.community.request.CommunityDetailsRequest;
import com.dure.imonitor.community.request.CommunityLatLongRequest;
import com.dure.imonitor.community.request.CommunityListForCloningRequest;
import com.dure.imonitor.community.request.CommunityRegistrationRequest;
import com.dure.imonitor.community.request.CommunityTemplateRequest;
import com.dure.imonitor.community.request.CommunityUpdateRequest;
import com.dure.imonitor.community.request.DefineViewTypeForContentListRequest;
import com.dure.imonitor.community.request.GetAssistedModelFlagRequest;
import com.dure.imonitor.community.request.GetAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.GetChannelListByCommunityIdRequest;
import com.dure.imonitor.community.request.GetCommunityCategoryListRequest;
import com.dure.imonitor.community.request.GetCommunityChannelConfigurationRequest;
import com.dure.imonitor.community.request.GetCommunityEvidenceCaptureFlagsRequest;
import com.dure.imonitor.community.request.GetCommunityPaymentGatewayConfigurationRequest;
import com.dure.imonitor.community.request.GetCommunityProgramWiseAndLanguageRequest;
import com.dure.imonitor.community.request.GetCommunityProgramWiseRequest;
import com.dure.imonitor.community.request.GetCommunityProvinceRequest;
import com.dure.imonitor.community.request.GetCommunityRegionRequest;
import com.dure.imonitor.community.request.GetCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.GetCommunitySupportListRequest;
import com.dure.imonitor.community.request.GetCommunityWiseLanguagesRequest;
import com.dure.imonitor.community.request.GetConfigurationRequest;
import com.dure.imonitor.community.request.GetDashboardConfigurationByCommunityIdRequest;
import com.dure.imonitor.community.request.GetDemographicProfileContentRequest;
import com.dure.imonitor.community.request.GetDistrictWiseIndicatorRequest;
import com.dure.imonitor.community.request.GetFacilityWiseCounterRequest;
import com.dure.imonitor.community.request.GetGlobalFiltersForAllLanguagesRequest;
import com.dure.imonitor.community.request.GetGlobalFiltersForCommunityRequest;
import com.dure.imonitor.community.request.GetHybridLocationComponentRequest;
import com.dure.imonitor.community.request.GetJiraFeeedbackForCommunityRequest;
import com.dure.imonitor.community.request.GetLoggedOutFlagRequest;
import com.dure.imonitor.community.request.GetMandERequest;
import com.dure.imonitor.community.request.GetOperationalOverviewContentRequest;
import com.dure.imonitor.community.request.GetOperationalOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetPDFDataByCommunityIdRequest;
import com.dure.imonitor.community.request.GetProgramDataByIdRequest;
import com.dure.imonitor.community.request.GetResponderNotificationFlagRequest;
import com.dure.imonitor.community.request.GetServiceMetaDataRequest;
import com.dure.imonitor.community.request.GetServiceMetaDataResponse;
import com.dure.imonitor.community.request.GetSurveyMetaDataRequest;
import com.dure.imonitor.community.request.GetTemplatesByCommunityIdRequest;
import com.dure.imonitor.community.request.GetTranslationsByCommunityIdForRegisteredLanguagesRequest;
import com.dure.imonitor.community.request.GetTranslationsByCommunityIdRequest;
import com.dure.imonitor.community.request.GetUserReportingThresholdRequest;
import com.dure.imonitor.community.request.IdentifyUserTypeRequest;
import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.request.PublishCommunityRequest;
import com.dure.imonitor.community.request.RaiseJiraIssueForCommunityRequest;
import com.dure.imonitor.community.request.SaveCommunityCategoryRequest;
import com.dure.imonitor.community.request.SaveCommunityChannelConfigurationRequest;
import com.dure.imonitor.community.request.SaveCommunityPaymentGatewayConfigurationRequest;
import com.dure.imonitor.community.request.SaveCommunitySupportRequest;
import com.dure.imonitor.community.request.SaveCommunityTemplateRequest;
import com.dure.imonitor.community.request.SetCommunityEvidenceCaptureFlagsRequest;
import com.dure.imonitor.community.request.SetCommunityForCloningRequest;
import com.dure.imonitor.community.request.SetJiraFeeedbackAttachmnetForCommunityRequest;
import com.dure.imonitor.community.request.SetJiraFeeedbackForCommunityRequest;
import com.dure.imonitor.community.request.UpdateAutomatedRemainderWithQuestionnaireRequest;
import com.dure.imonitor.community.request.UpdateCommunitySectionLinkingRequest;
import com.dure.imonitor.community.request.UpdateLayoutDetailsRequest;
import com.dure.imonitor.community.request.UpdateLoginPinResetTimeRequest;
import com.dure.imonitor.community.request.UpdateProgramDataRequest;
import com.dure.imonitor.community.request.UpdateResponderNotificationsRequest;
import com.dure.imonitor.community.request.VerifyEmailPasswordRequest;
import com.dure.imonitor.community.request.VerifyTokenRequest;
import com.dure.imonitor.community.response.AAAQIndicatorWiseResponse;
import com.dure.imonitor.community.response.AppversionResponse;
import com.dure.imonitor.community.response.CloningDataListByCommunityIdResponse;
import com.dure.imonitor.community.response.CommunityDetailsResponse;
import com.dure.imonitor.community.response.CommunityLatLongResponse;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.community.response.CommunityRegistrationResponse;
import com.dure.imonitor.community.response.CommunityUpdateResponse;
import com.dure.imonitor.community.response.GetChannelListByCommunityIdResponse;
import com.dure.imonitor.community.response.GetCommunityChannelConfigurationResponse;
import com.dure.imonitor.community.response.GetCommunityDetailsResponse;
import com.dure.imonitor.community.response.GetCommunityEvidenceCaptureFlagsResponse;
import com.dure.imonitor.community.response.GetCommunityListResponse;
import com.dure.imonitor.community.response.GetCommunityPaymentGatewayConfigurationResponse;
import com.dure.imonitor.community.response.GetDashboardConfigurationByCommunityIdResponse;
import com.dure.imonitor.community.response.GetDemographicProfileContentResponse;
import com.dure.imonitor.community.response.GetFacilityWiseCounterResponse;
import com.dure.imonitor.community.response.GetGlobalFiltersForCommunityResponse;
import com.dure.imonitor.community.response.GetHybridLocationComponentResponse;
import com.dure.imonitor.community.response.GetIndicatorWiseDemographicsByCommunityIdResponse;
import com.dure.imonitor.community.response.GetMasterLanguageListResponse;
import com.dure.imonitor.community.response.GetOperationalOverviewContentResponse;
import com.dure.imonitor.community.response.GetPDFDataByCommunityIdResponse;
import com.dure.imonitor.community.response.GetProgramDataByIdResponse;
import com.dure.imonitor.community.response.GetSurveyMetaDataResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdForRegisteredLanguagesResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdResponse;
import com.dure.imonitor.community.response.IdentifyUserTypeResponse;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.community.response.OverviewResponseWithGlobalFilters;
import com.dure.imonitor.community.response.VerifyEmailPasswordResponse;
import com.dure.imonitor.nearme.response.GetUserLocationByServiceQuestionIdResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.response.OverviewResponse;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.validation.Valid;
import net.sf.json.JSONObject;


public interface CommunityService {

	List<GetMasterLanguageListResponse> getMasterLangugageList(UserDTO userDTO);

	GetTranslationsByCommunityIdResponse getTranslationsByCommunityId( GetTranslationsByCommunityIdRequest getTranslationsByCommunityId, UserDTO userDTO);

	TranslationsDTO addTranslationsByCommunityId(TranslationsDTO translationsDTO,UserDTO userDTO);

	CommunityRegistrationResponse registerCommunity(CommunityRegistrationRequest communityRegistrationRequest, UserDTO userDTO);

	TranslationsDTO updateTranslationsByCommunityId(TranslationsDTO translationsDTO, UserDTO userDTO);

	List<CommunityLanguageLinking> getCommunityWiseLanguages(GetCommunityWiseLanguagesRequest getCommunityWiseLanguageRequest, UserDTO userDTO);

	LoginResponse dashboardLogin(LoginRequest loginRequest);
	
	GetDashboardConfigurationByCommunityIdResponse getDashboardConfigurationByCommunityId(GetDashboardConfigurationByCommunityIdRequest getDashboardConfigurationByCommunityIdRequest , UserDTO userDTO);
	
	CommunityUpdateResponse updateCommunity(CommunityUpdateRequest communityUpdateRequest, UserDTO userDTO);
	
	CommunityDetailsResponse getCommunityDetails(CommunityDetailsRequest communityDetailsRequest, UserDTO userDTO);
	
	CommunitySocialApiDTO publishCommunity(PublishCommunityRequest publishCommunityRequest, UserDTO userDTO);
	
	GetTranslationsByCommunityIdForRegisteredLanguagesResponse getTranslationsByCommunityIdForRegisteredLanguages(
			GetTranslationsByCommunityIdForRegisteredLanguagesRequest getTranslationsByCommunityIdForRegisteredLanguagesRequest,
			UserDTO userDTO);

	TranslationsDTO deleteLabelFromTranslationsByCommunityId(TranslationsDTO translationsDTO, UserDTO userDTO);

	AppversionResponse getAppVersion(CommunityDetailsRequest communityDetailsRequest, UserDTO userDTO);

	String addProgramData(AddProgramDataRequest addProgramDataRequest, UserDTO userDTO);

	String updateProgramData(UpdateProgramDataRequest updateProgramDataRequest, UserDTO userDTO);

	List<GetProgramDataByIdResponse> getProgramDataById(GetProgramDataByIdRequest getProgramDataByIdRequest,
			UserDTO userDTO);

	CommunityBrandingDTO getCommunityBrandingByCommunityId(CommunityBrandingRequest communityBrandingRequest, UserDTO userDTO);

	CommunityTemplateLinkingDTO getTemplatesByCommunityId(
			GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest, UserDTO userDTO);

	String cloneCommunityData(CloneCommunityDataRequest cloneCommunityDataRequest, UserDTO userDTO);

	List<CommunityListResponse> communityListForCloning(CommunityListForCloningRequest communityListForCloningRequest, UserDTO userDTO);

	CloningDataListByCommunityIdResponse cloningDataListByCommunityId(
			CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest, UserDTO userDTO);

	String updateCommunityBranding(CommunityBrandingUpdateRequest communityBrandingUpdateRequest, UserDTO userDTO);

	GetChannelListByCommunityIdResponse getChannelListByCommunityId(
			GetChannelListByCommunityIdRequest getChannelListByCommunityIdRequest, UserDTO userDTO);

	String addChannelsForCommunityId(
			AddChannelsForCommunityIdRequest addChannelsForCommunityIdRequest, UserDTO userDTO);

	String defineViewTypeForContentList(DefineViewTypeForContentListRequest defineViewTypeForContentListRequest,
			UserDTO userDTO);

	String saveCommunityChannelConfiguration(
			SaveCommunityChannelConfigurationRequest saveCommunityChannelConfigurationRequest, UserDTO userDTO);

	GetCommunityChannelConfigurationResponse getCommunityChannelConfiguration(
			GetCommunityChannelConfigurationRequest getCommunityChannelConfigurationRequest, UserDTO userDTO);

	List<Community> getAllCommunities();

	CommunityChannelLinking getCommunityChannelLinking(String communityId);

	List<Community> getAllCommunitiesForUssdCode(String serviceCode);

	String saveCommunityPaymentGatewayConfiguration(
			SaveCommunityPaymentGatewayConfigurationRequest saveCommunityPaymentGatewayConfigurationRequest,
			UserDTO userDTO);

	GetCommunityPaymentGatewayConfigurationResponse getCommunityPaymentGatewayConfiguration(
			GetCommunityPaymentGatewayConfigurationRequest getCommunityPaymentGatewayConfigurationRequest,
			UserDTO userDTO);

  List<GetCommunityListResponse> getCommunityList(UserDTO userDTO);

  String saveCommunityTemplateList(SaveCommunityTemplateRequest saveCommunityTemplateRequest, UserDTO userDTO);

  String saveCommunitySupportList(SaveCommunitySupportRequest saveCommunitySupportRequest, UserDTO userDTO);

  String saveCommunityCategoryList(SaveCommunityCategoryRequest saveCommunityCategoryRequest, UserDTO userDTO);

  List<CommunityCategoryLinkingDTO> getCommunityCategoryList(
		GetCommunityCategoryListRequest getCommunityCategoryListRequest, UserDTO userDTO);

   List<CommunitySupportLinkingDTO> getCommunitySupportList(GetCommunitySupportListRequest getCommunitySupportListRequest,
		UserDTO userDTO);

CommunityDetailsResponse getCommunityAndBrandingDetails(CommunityDetailsRequest communityDetailsRequest,
		UserDTO userDTO);

CommunityTemplateLinkingDTO getMasterAndTemplatesByCommunityId(
		GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest, UserDTO userDTO);

void saveDefaultLocation(GeoLocation location);
List<CommunityListResponse> getBotConfigComminities();

List<CommunityLanguageLinking> getCommunityLinkedLanguages(String communityId);
OverviewResponse getOverviewResponse(GetUserCountForDashboardRequest getDetailsOfDashboardRequest, UserDTO userDTO);

CommunityLatLongResponse getCommunityLatLong(CommunityLatLongRequest communityLatLongRequest, UserDTO userDTO);

String addConfiguration(AddConfigurationRequest addConfigurationRequest, UserDTO userDTO); 

CommunityConfigurationDTO getConfiguration(GetConfigurationRequest getConfigurationRequest, UserDTO userDTO);

String addCommunitySectionLinking(AddCommunitySectionLinkingRequest addCommunitySectionLinkingRequest, UserDTO userDTO);

String updateCommunitySectionLinking(UpdateCommunitySectionLinkingRequest updateCommunitySectionLinkingRequest,
		UserDTO userDTO);

List<CommunitySectionLinking> getCommunitySectionLinking(
		GetCommunitySectionLinkingRequest getCommunitySectionLinkingRequest, UserDTO userDTO);

List<CommunityListResponse> getAllCommunities(UserDTO userDTO);

String updateCommunityTemplate(CommunityTemplateRequest templateRequest, UserDTO userDTO);

String updateCommunityTemplateConfig(CommunityTemplateRequest templateRequest, UserDTO userDTO);

String updateResponderNotifications(UpdateResponderNotificationsRequest updateResponderNotificationsRequest,
		UserDTO userDTO);

List<CommunityListResponse> getAllActiveCommunities(UserDTO userDTO);


String broadcastNotificationsviaSocialMediaChannels(BroadcastNotificationsviaSocialMediaChannelsRequest broadcastNotificationsviaSocialMediaChannelsRequest,UserDTO userDTO);

Boolean getResponderNotificationFlag(GetResponderNotificationFlagRequest getResponderNotificationFlagRequest,
		UserDTO userDTO);

CommunityRegion getCommunityRegions(GetCommunityRegionRequest getCommunityRegionRequest,UserDTO userDTO);


Boolean getAssistedModelFlag(GetAssistedModelFlagRequest getAssistedModelFlagRequest,UserDTO userDTO);


String updateLoginPinResetTime(UpdateLoginPinResetTimeRequest updateLoginPinResetTimeRequest, UserDTO userDTO);

VerifyEmailPasswordResponse verifyEmailPassword(VerifyEmailPasswordRequest verifyEmailPasswordRequest);


IdentifyUserTypeResponse IdentifyUserType(IdentifyUserTypeRequest identifyUserTypeRequest, UserDTO userDTO);

VerifyEmailPasswordResponse verifyToken(VerifyTokenRequest tokenRequest);

void generatePin(VerifyTokenRequest tokenRequest);

LoginResponse kioskLogin(KioskLoginRequest kioskloginRequest);

String addLayoutDetails(AddLayoutDetailsRequest addLayoutDetailsRequest, UserDTO userDTO);


String updateLayoutDetails(UpdateLayoutDetailsRequest updateLayoutDetailsRequest, UserDTO userDTO);

String addCommunityProgramWise(AddCommunityProgramWiseRequest addCommunityProgramWiseRequest, UserDTO userDTO);

CommunityProgramWise getCommunityProgramWise(GetCommunityProgramWiseRequest getCommunityProgramWiseRequest, UserDTO userDTO);

CommunityProgramWise getCommunityProgramAndLanguageWise(GetCommunityProgramWiseAndLanguageRequest getCommunityProgramWiseAndLanguageRequest, UserDTO userDTO);

String addCommunityRegions(AddCommunityRegionRequest addCommunityRegionRequest , UserDTO userDTO);

String addCommunityProvince(AddCommunityProvinceRequest addCommunityProvinceRequest , UserDTO userDTO);

CommunityProvince getCommunityProvince(GetCommunityProvinceRequest getCommunityRequest ,UserDTO userDTO);

String setCommunityEvidenceCaptureFlags(SetCommunityEvidenceCaptureFlagsRequest setCommunityEvidenceCaptureFlagsRequest,
		UserDTO userDTO);

GetCommunityEvidenceCaptureFlagsResponse getCommunityEvidenceCaptureFlags(GetCommunityEvidenceCaptureFlagsRequest getCommunityEvidenceCaptureFlagsRequest,
		UserDTO userDTO);

GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunity(
		GetGlobalFiltersForCommunityRequest getGlobalFiltersForCommunityRequest, UserDTO userDTO);

OverviewResponseWithGlobalFilters getOverviewContentWithGlobalFilters(
		GetOverviewContentWithGlobalFiltersRequest getOverviewContentWithGlobalFiltersRequest, UserDTO userDTO);

String setCommunityForCloning(SetCommunityForCloningRequest setCommunityForCloningRequest, UserDTO userDTO);

String raiseJiraIssueForCommunity(RaiseJiraIssueForCommunityRequest raiseJiraIssueForCommunityRequest, UserDTO userDTO);

String setJiraFeeedbackForCommunity(SetJiraFeeedbackForCommunityRequest setJiraFeeedbackForCommunityRequest,
		UserDTO userDTO);

JiraConfiguration getJiraFeeedbackForCommunity(GetJiraFeeedbackForCommunityRequest getJiraFeeedbackForCommunityRequest,
		UserDTO userDTO);

String setJiraFeeedbackAttachmnetForCommunity(
		SetJiraFeeedbackAttachmnetForCommunityRequest setJiraFeeedbackAttachmnetForCommunityRequest, UserDTO userDTO);

GetOperationalOverviewContentResponse getOperationalOverviewContent(
		GetOperationalOverviewContentRequest getOperationalOverviewContentRequest, UserDTO userDTO);

GetDemographicProfileContentResponse getDemographicProfileContent(
		GetDemographicProfileContentRequest getDemographicProfileContentRequest, UserDTO userDTO);

GetOperationalOverviewContentResponse getOperationalOverviewContentWithGlobalFilters(
		GetOperationalOverviewContentWithGlobalFiltersRequest getOperationalOverviewContentWithGlobalFiltersRequest,
		UserDTO userDTO);

Long getUserReportingThreshold(GetUserReportingThresholdRequest getUserReportingThresholdRequest, UserDTO userDTO);

String addServerConfigurationByCommunityId(AddServerConfigurationRequest serverConfigurationRequest);

List<ServerConfiguration> getCommunityServerConfiguration(AddServerConfigurationRequest serverConfigurationRequest);

GetPDFDataByCommunityIdResponse getPDFDataByCommunityId(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest);

GetIndicatorWiseDemographicsByCommunityIdResponse getIndicatorWiseAgeGenderByCommunityId(
		GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest);


GetPDFDataByCommunityIdResponse getGenderUserTypeAndTPT(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest);

Map<String, List<Map<String, Long>>> getDistrictWiseIndicator(
		GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest);

List<GetGlobalFiltersForCommunityResponse> getGlobalFiltersForAllLanguages(
		GetGlobalFiltersForAllLanguagesRequest getGlobalFiltersForAllLanguagesRequest, UserDTO userDTO);

GetFacilityWiseCounterResponse getFaciltyWiseCounter(
		GetFacilityWiseCounterRequest getFacilityWiseCounterRequest);

GetPDFDataByCommunityIdResponse getSocialIndicator(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest);

String addAutomatedRemainderWithQuestionnaire(
		AddAutomatedRemainderWithQuestionnaireRequest addAutomatedRemainderWithQuestionnaireRequest, UserDTO userDTO);

String updateAutomatedRemainderWithQuestionnaire(
		UpdateAutomatedRemainderWithQuestionnaireRequest updateAutomatedRemainderWithQuestionnaireRequest,
		UserDTO userDTO);

List<AutomatedRemainder> getAutomatedRemainderWithQuestionnaire(
		GetAutomatedRemainderWithQuestionnaireRequest getAutomatedRemainderWithQuestionnaireRequest, UserDTO userDTO);

String removeGlobalFilterApplicantFilterReportLineListCacheData();

String removePDFDataFromCache() throws JsonProcessingException;

GetUserLocationByServiceQuestionIdResponse getUserLocationByServiceIndicator(
		@Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest);

GetPDFDataByCommunityIdResponse serviceIndicatorWiseLineChart(
		GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest);

GetPDFDataByCommunityIdResponse getCumulativeAndMonthWise(
		GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest);

AAAQIndicatorWiseResponse aaaqIndicatorWise(
		@Valid GetPDFDataByCommunityIdRequest getAAAQIndicatorChart);


Map<String,Map<String,List<Map<String, Long>>>> getUserLocationForHighChartByServiceIndicator(
		@Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest);

String hardremovePDFDataFromCache();

//String removePDFDataFromCacheByCommunityId(String communityId, Boolean hardReload, Long roleId, String selectedOption) throws JsonProcessingException;

List<UserLoggedActivity> getUserActivityByDate(GetLoggedOutFlagRequest getLoggedOutFlagRequest);

void setUserLoggedOut(String communityId, Long userId, Date date, String userName, Date createdDate);

Community save(Community community);

String removeMobileCacheData(String communityId);

String addHybridLocationComponent(@Valid AddHybridLocationComponentRequest addHybridLocationComponentRequest,
		UserDTO userDTO);

GetHybridLocationComponentResponse getHybridLocationComponent(
		@Valid GetHybridLocationComponentRequest getHybridLocationComponentRequest, UserDTO userDTO);

String addMandEJson(GetMandERequest getMandERequest);

List<MandE> getMandEdata();

List<MandE> getMandEdataBycommunityId(GetMandERequest getMandERequest);

Community findCommunityByCommunityId(String community);

boolean isCache(String communityId);

CacheDTO cacheValidate(String communityId);

Map<String, Long> getTBPeopleCount(GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest);

JSONObject assistedModelUserLogin(AssistedModelLoginRequest loginRequest);

List<String> getAllCommunityIds();

List<GetCommunityDetailsResponse> getAllCommunityDetails();

GetServiceMetaDataResponse getServiceMetaDataForCommunity(GetServiceMetaDataRequest request);

GetSurveyMetaDataResponse getSurveyMetaDataForCommunity(@Valid GetSurveyMetaDataRequest request);

ServiceExcelGenerationResponse downloadTemplate(String communityId) throws Exception;

void processUploadedExcelForTranslations(MultipartFile file, String communityId, String labelType,
		UserDTO userDTO) throws Exception;


Map<String,Map<String,Long>> getUserLocationForHighChartByServiceIndicator1(
		@Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest);

String updateDuplicateMapping(String communityId);

Map<String,Map<String,String>> getSocialCascadeAndTBIndicator(String communityId);

String updateStaticCount(GetSurveyMetaDataRequest request);

String deleteKeyFromStaticCount(GetSurveyMetaDataRequest request);

StaticCount getStaticCountByCommunityId(String communityId, String surveyCategory);

String removePDFDataFromCacheByCommunityId(String communityId, Boolean hardReload, Long roleId, String selectedOption,
		Boolean syncCommunityExcel, Boolean syncServiceExcel, Boolean syncReportExcel) throws JsonProcessingException;


}
