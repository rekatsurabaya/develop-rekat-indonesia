package com.dure.imonitor.master.service;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.dto.MasterLanguageDTO;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.master.dto.MasterCaseStatusDTO;
import com.dure.imonitor.master.dto.MasterCategoryDTO;
import com.dure.imonitor.master.dto.MasterChannelTypeDTO;
import com.dure.imonitor.master.dto.MasterCommunityTypeDTO;
import com.dure.imonitor.master.dto.MasterConfiguarationTimeDTO;
import com.dure.imonitor.master.dto.MasterContentTypeDTO;
import com.dure.imonitor.master.dto.MasterCountryCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterDistrictCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterPageDTO;
import com.dure.imonitor.master.dto.MasterProviderDTO;
import com.dure.imonitor.master.dto.MasterProvinceCommunityWiseDTO;
import com.dure.imonitor.master.dto.MasterRoleTypeDTO;
import com.dure.imonitor.master.dto.MasterSupportDTO;
import com.dure.imonitor.master.dto.MasterTemplateDTO;
import com.dure.imonitor.master.dto.MasterTimeZoneDTO;
import com.dure.imonitor.master.model.CategoryType;
import com.dure.imonitor.master.model.CountryISOMapping;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrict;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProgram;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.model.MasterTriggerWordsForBot;
import com.dure.imonitor.master.model.ProvinceISOMapping;
import com.dure.imonitor.master.request.AddMasterCountryRequest;
import com.dure.imonitor.master.request.AddMasterDistrictRequest;
import com.dure.imonitor.master.request.AddMasterFacilitySurveyMappingRequest;
import com.dure.imonitor.master.request.AddMasterISOCountryMappingRequest;
import com.dure.imonitor.master.request.AddMasterLanguageRequest;
import com.dure.imonitor.master.request.AddMasterPagesRequest;
import com.dure.imonitor.master.request.AddMasterProgramRequest;
import com.dure.imonitor.master.request.AddMasterProvinceRequest;
import com.dure.imonitor.master.request.AddOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.CheckServiceBasedOnRegistration;
import com.dure.imonitor.master.request.GetCategoryTypeRequest;
import com.dure.imonitor.master.request.GetMasterFacilitySurveyMappingtRequest;
import com.dure.imonitor.master.request.GetMasterISOCountryListRequest;
import com.dure.imonitor.master.request.GetMasterISOProvinceListRequest;
import com.dure.imonitor.master.request.GetMasterLocationDataUsingCommunityIdRequest;
import com.dure.imonitor.master.request.GetOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.GetProgarmFirebaseCounterRequest;
import com.dure.imonitor.master.request.GetTopUsersWithPointsRequest;
import com.dure.imonitor.master.request.MasterCountryCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterDistrictCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterDistrictrequest;
import com.dure.imonitor.master.request.MasterLocationDataByCountryIdRequest;
import com.dure.imonitor.master.request.MasterProvinceCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterProvincerequest;
import com.dure.imonitor.master.request.UpdateMasterLanguageRequest;
import com.dure.imonitor.master.request.UpdateOrganizationForCommunityRequest;
import com.dure.imonitor.master.request.UpdateProgramForCommunityRequest;
import com.dure.imonitor.master.response.GetLangAndMstCommunityTypeList;
import com.dure.imonitor.master.response.GetMasterCaseStatusList;
import com.dure.imonitor.master.response.GetMasterCommunityTypeList;
import com.dure.imonitor.master.response.GetMasterContentTypeList;
import com.dure.imonitor.master.response.GetMasterViewTypeList;
import com.dure.imonitor.master.response.GetOrganizationForCommunityResponse;
import com.dure.imonitor.master.response.GetUserDataFromFirebaseResponse;
import com.dure.imonitor.master.response.MasterPagesListResponse;
import com.dure.imonitor.master.response.ServiceBasedOnRegistrationResponse;
import com.dure.imonitor.master.response.UserRewardsExcelGenerationResponse;
import com.dure.imonitor.rasabot.dto.BotDatabaseDetailsDTO;
import com.dure.imonitor.rasabot.model.BotDatabaseDetails;
import com.dure.imonitor.rasabot.request.GetBotDatabaseDetailsRequest;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;
import com.dure.imonitor.user.request.UserRewardExcelGenerationRequest;

import net.sf.json.JSONArray;

public interface MasterDataService {

	List<MasterDistrict> getMasterDistrictsByCountryIdAndProvinceId(MasterDistrictrequest m, UserDTO userDTO);

	List<MasterProvince> getMasterProvinceByCountryId(MasterProvincerequest mpr, UserDTO userDTO);

	List<MasterCountry> getAllMasterCountry(UserDTO userDTO);

	List<MasterCountryCommunitywise> getMasterCountryCommunitywise(
			MasterCountryCommunitywiseRequest masterCountryCommunitywiseRequest, UserDTO userDTO);

	List<MasterProvinceCommunitywise> getMasterProvinceCommunitywise(
			MasterProvinceCommunitywiseRequest masterProvinceCommunitywiseRequest, UserDTO userDTO);

	MasterContentTypeDTO addMasterContentType(MasterContentTypeDTO masterContentTypeDTO, UserDTO userDTO);

	MasterContentTypeDTO updateMasterContentType(MasterContentTypeDTO masterContentTypeDTO, UserDTO userDTO);

	List<GetMasterContentTypeList> getMasterContentTypeList(UserDTO userDTO);

	MasterCaseStatusDTO addMasterCaseStatus(MasterCaseStatusDTO masterCaseStatusDTO, UserDTO userDTO);

	MasterCaseStatusDTO updateMasterCaseStatus(MasterCaseStatusDTO masterCaseStatusDTO, UserDTO userDTO);

	List<GetMasterCaseStatusList> getMasterCaseStatusList(UserDTO userDTO);

	MasterCommunityTypeDTO addMasterCommunityType(MasterCommunityTypeDTO masterCommunityTypeDTO, UserDTO userDTO);

	MasterCommunityTypeDTO updateMasterCommunityType(MasterCommunityTypeDTO masterCommunityTypeDTO, UserDTO userDTO);

	List<GetMasterCommunityTypeList> getMasterCommunityTypeList(UserDTO userDTO);

	List<MasterTemplateDTO> getMasterTemplateList(UserDTO userDTO);

	List<MasterRoleTypeDTO> getMasterRoleTypeList(UserDTO userDTO);

	List<MasterChannelTypeDTO> getMasterChannelTypeList(UserDTO userDTO);

	List<MasterConfiguarationTimeDTO> getMasterConfiguarationTimeList(UserDTO userDTO);

	List<GetMasterViewTypeList> getMasterViewTypeList(UserDTO userDTO);

	MasterTriggerWordsForBot getMasterTriggerWords(UserDTO userDTO);

	List<MasterService> getMasterServiceListByCommunityId(String communityId, Long languageId);

	List<ServiceQuestions> getServiceQuestionsByCommunityAndServiceId(String communityId, Long serviceId,
			Long languageId);

	List<ServiceDependentQuestions> getByQuestionIdAndLanguageIdAndSelectedOption(Long serviceQuestionId,
			Long languageId, JSONArray selectedOption);

	List<ServiceQuestions> getServiceQuestionsByServiceQuestionId(String communityId, Long serviceId,
			Long serviceQuestionId);

	List<ServiceDependentQuestions> getServiceDependentQuestionsByQuestionId(Long questionId);

	List<MasterSupportDTO> getMasterSupportList(UserDTO userDTO);

	List<MasterCategoryDTO> getMasterCategoryList(UserDTO userDTO);

	GetLangAndMstCommunityTypeList getLanguageAndMasterCommunityTypeList(UserDTO userDTO);

	String addMasterLanguage(AddMasterLanguageRequest addMasterLanguageRequest, UserDTO userDTO);

	String updateMasterLanguage(UpdateMasterLanguageRequest updateMasterLanguageRequest, UserDTO userDTO);

	List<MasterLanguageDTO> getMasterLanguageList(UserDTO userDTO);

	List<CategoryType> getCategoryTypeList(GetCategoryTypeRequest getCategoryTypeRequest, UserDTO userDTO);

	BotDatabaseDetailsDTO addBotDatabaseDetails(BotDatabaseDetailsDTO botDatabaseDetailsDTO, UserDTO userDTO);

	BotDatabaseDetailsDTO updateBotDatabaseDetails(BotDatabaseDetailsDTO botDatabaseDetailsDTO, UserDTO userDTO);

	List<BotDatabaseDetails> getBotDetailsList(GetBotDatabaseDetailsRequest getBotDatabaseDetailsRequest,
			UserDTO userDTO);

	List<MasterTimeZoneDTO> getMasterTimeZone(UserDTO userDTO);

	List<MasterPageDTO> getMasterPageList(UserDTO userDTO);

	List<MasterProviderDTO> getMasterProviderList(UserDTO userDTO);

	String addMasterProgram(AddMasterProgramRequest addMasterProgramRequest, UserDTO userDTO);

	List<MasterProgram> getMasterProgram(UserDTO userDTO);

	String addMasterPages(AddMasterPagesRequest addMasterPagesRequest, UserDTO userDTO);

	MasterPagesListResponse getMasterPagesList(UserDTO userDTO);

	String addMasterISOCountryMapping(AddMasterISOCountryMappingRequest addMasterISOCountryMappingRequest,
			UserDTO userDTO);

	List<CountryISOMapping> getMasterISOCountryList(GetMasterISOCountryListRequest getMasterISOCountryListRequest,
			UserDTO userDTO);

	List<ProvinceISOMapping> getMasterISOProvinceList(GetMasterISOProvinceListRequest getMasterISOProvinceListRequest,
			UserDTO userDTO);

	String addMasterFacilitySurveyMapping(AddMasterFacilitySurveyMappingRequest addMasterFacilitySurveyMappingRequest,
			UserDTO userDTO);

	List<MasterFacilitySurveyLinking> getMasterFacilitySurveyMapping(
			GetMasterFacilitySurveyMappingtRequest getMasterFacilitySurveyMappingRequest, UserDTO userDTO);

	JSONArray getMasterLocationDataByCountryIds(
			MasterLocationDataByCountryIdRequest masterLocationDataByCountryIdRequest, UserDTO userDTO);

	String removeMasterDataCache();

	String updateAndAddMasterCountryCommunityWise(MasterCountryCommunityWiseDTO masterCountryCommunityWiseDTO,
			UserDTO userDTO);

	String updateAndAddMasterProvinceCommunityWise(MasterProvinceCommunityWiseDTO masterProvinceCommunityWiseDTO,
			UserDTO userDTO);

	JSONArray getMasterLocationDataUsingCommunityId(
			GetMasterLocationDataUsingCommunityIdRequest getMasterLocationDataUsingCommunityIdRequest, UserDTO userDTO);

	String updateAndAddMasterDistrictCommunityWise(MasterDistrictCommunityWiseDTO masterDistrictCommunityWiseDTO,
			UserDTO userDTO);

	List<MasterDistrictCommunitywise> getMasterDistrictCommunitywise(
			MasterDistrictCommunitywiseRequest masterDistrictCommunitywiseRequest, UserDTO userDTO);

	String addOrganizationForCommunity(AddOrganizationForCommunityRequest addOrganizationForCommunityRequest,
			UserDTO userDTO);

	String updateOrganizationForCommunity(UpdateOrganizationForCommunityRequest updateOrganizationForCommunityRequest,
			UserDTO userDTO);

	GetOrganizationForCommunityResponse getOrganizationForCommunity(
			GetOrganizationForCommunityRequest getOrganizationForCommunityRequest, UserDTO userDTO);

	String updateProgramForCommunity(UpdateProgramForCommunityRequest updateProgramForCommunityRequest,
			UserDTO userDTO);

	Map<String, Long> getProgarmFirebaseCounter(GetProgarmFirebaseCounterRequest getProgarmFirebaseCounterRequest,
			UserDTO userDTO);

	String removegetProgarmFirebaseCounterFromCache();

	MasterService save(MasterService masterService);

	Map<String, Map<String, Map<String, Object>>> getUserDatafromFirebase(
			GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest, UserDTO userDTO);
	
	public Map<String, Map<String, Map<String, Object>>> getUserDataGsonfromFirebase(
	        GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest, UserDTO userDTO);

	UserRewardsExcelGenerationResponse userRewardExcelGenerationFromFirebase(
			UserRewardExcelGenerationRequest userRewardExcelGenerationRequest, UserDTO userDTO);

	List<GetUserDataFromFirebaseResponse> userRewardJsonGenerationFromFirebase(
			UserRewardExcelGenerationRequest userRewardExcelGenerationRequest, UserDTO userDTO);

	List<Map<String, Object>> getTopUsersWithPoints(GetTopUsersWithPointsRequest getTopUsersWithPointsRequest,
			UserDTO userDTO);

	List<String> performLuckyDraw(GetTopUsersWithPointsRequest getTopUsersWithPointsRequest, UserDTO userDTO);

	MasterCountryCommunitywise addOrUpdateMasterCountry(AddMasterCountryRequest addMasterCountryRequest);

	MasterProvinceCommunitywise addOrUpdateMasterProvince(AddMasterProvinceRequest addMasterProvinceRequest);

	MasterDistrictCommunitywise addOrUpdateMasterDistrict(AddMasterDistrictRequest addMasterDistrictRequest);

	List<Map<String, Object>> fetchUserwiseUsageFromFirebase(String communityId);

	Map<String, Long> getActiveUserCountFromFirebase(String communityId);

	ServiceBasedOnRegistrationResponse checkServiceBasedOnRegistration(CheckServiceBasedOnRegistration request);

//	Map<String, Map<String, Object>> getUserPointsDatafromFirebase(
//			GetUserPointsDatafromFirebaseRequest getUserPointsDatafromFirebaseRequest, UserDTO userDTO);

}
