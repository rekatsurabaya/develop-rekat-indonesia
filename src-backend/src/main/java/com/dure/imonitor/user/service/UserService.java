package com.dure.imonitor.user.service;

import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.master.model.MasterCity;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.controller.UpdateUserStatusCIHRRequest;
import com.dure.imonitor.user.dto.BulkUserUploadResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserForLiveChat;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.request.AddApplicantForBroadcastMessageRequest;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.request.AddCalenderRemainderForUserRequest;
import com.dure.imonitor.user.request.AddChatHistoryOnGroupUsingUserIdRequest;
import com.dure.imonitor.user.request.AddChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.AddOfflineAssistedUsersRequest;
import com.dure.imonitor.user.request.AddUpdateUserIndicatorQuestionMappingRequest;
import com.dure.imonitor.user.request.AddUserForCommunityRequest;
import com.dure.imonitor.user.request.AddUserForLiveChatRequest;
import com.dure.imonitor.user.request.ApplicantIfExistRequest;
import com.dure.imonitor.user.request.ApproveApplicantForForumChatRequest;
import com.dure.imonitor.user.request.ApproveUserRequest;
import com.dure.imonitor.user.request.BulkApplicantRegistrationRequest;
import com.dure.imonitor.user.request.ChangeRoleTypeUsingCommunityIdRequest;
import com.dure.imonitor.user.request.ChangeUserRegistrationMappingRequest;
import com.dure.imonitor.user.request.CheckForumChatIsApprovedRequest;
import com.dure.imonitor.user.request.CommunityExcelGenerationRequest;
import com.dure.imonitor.user.request.DataAggregationForUserRequest;
import com.dure.imonitor.user.request.DeclineUserRequest;
import com.dure.imonitor.user.request.DeleteUserRequest;
import com.dure.imonitor.user.request.ForgotPasswordRequest;
import com.dure.imonitor.user.request.GetAllIndicatorInfoByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.request.GetApplicantsByHealthWorkerIdRequest;
import com.dure.imonitor.user.request.GetBroadcastMessagesByCommunityIdAndUserIdRequest;
import com.dure.imonitor.user.request.GetCalenderRemaindersForUserAppRequest;
import com.dure.imonitor.user.request.GetCalenderRemaindersForUserRequest;
import com.dure.imonitor.user.request.GetChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.GetCihrUserDataTableRequest;
import com.dure.imonitor.user.request.GetCihrUserTrendChartRequest;
import com.dure.imonitor.user.request.GetCohortCountRequest;
import com.dure.imonitor.user.request.GetCohortCountUserWiseRequest;
import com.dure.imonitor.user.request.GetCommunityListForUserRequest;
import com.dure.imonitor.user.request.GetCountryListRequest;
import com.dure.imonitor.user.request.GetFacilityListRequest;
import com.dure.imonitor.user.request.GetForumGroupMsgCountForUserByCommunityIdRequest;
import com.dure.imonitor.user.request.GetHealthWorkerByCommunityIdRequest;
import com.dure.imonitor.user.request.GetMasterCityNamesRequest;
import com.dure.imonitor.user.request.GetMasterProvinceNamesRequest;
import com.dure.imonitor.user.request.GetMonthWiseUsersCountRequest;
import com.dure.imonitor.user.request.GetPatientByUserIdRequest;
import com.dure.imonitor.user.request.GetProvinceDistrictListRequest;
import com.dure.imonitor.user.request.GetRegAdminByCommunityRequest;
import com.dure.imonitor.user.request.GetReportedUserListRequest;
import com.dure.imonitor.user.request.GetRoleTypeListforVoiceBotRequest;
import com.dure.imonitor.user.request.GetTrendSummaryChartRequest;
import com.dure.imonitor.user.request.GetUnaidsDashboarOverviewCounterseRequest;
import com.dure.imonitor.user.request.GetUniqueUserDataChannelWiseRequest;
import com.dure.imonitor.user.request.GetUserAppVersionRequest;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.request.GetUserDetailsForBotRequest;
import com.dure.imonitor.user.request.GetUserForLiveChatListRequest;
import com.dure.imonitor.user.request.GetUserIdReferredDataRequest;
import com.dure.imonitor.user.request.GetUserIndicatorQuestionMappingRequest;
import com.dure.imonitor.user.request.GetUserListByHealthWorkerIdRequest;
import com.dure.imonitor.user.request.GetUserProfileRequest;
import com.dure.imonitor.user.request.GetUserRegistrationAnalysisByChannelTypeRequest;
import com.dure.imonitor.user.request.GetUserRegistrationInfoByUserIdRequest;
import com.dure.imonitor.user.request.GetUserRegistrationListRequest;
import com.dure.imonitor.user.request.GetUserStatusRequest;
import com.dure.imonitor.user.request.GetUsersByCommunityIdRequest;
import com.dure.imonitor.user.request.GetUsersByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.GetVoiceBotInfoForUserRequest;
import com.dure.imonitor.user.request.InactiveUserRequest;
import com.dure.imonitor.user.request.LastActive30DaysRequest;
import com.dure.imonitor.user.request.ListApplicantChatApprovalRequest;
import com.dure.imonitor.user.request.LuckyDrawRequest;
import com.dure.imonitor.user.request.MailBodyRequest;
import com.dure.imonitor.user.request.ResetPasswordRequest;
import com.dure.imonitor.user.request.ResetPinRequest;
import com.dure.imonitor.user.request.SearchUserByNameRequest;
import com.dure.imonitor.user.request.SelectRoleTypeforCustomRequest;
import com.dure.imonitor.user.request.SelectRoleTypeforProductRequest;
import com.dure.imonitor.user.request.SetUserAppVersionRequest;
import com.dure.imonitor.user.request.SkippedFlagUpdate;
import com.dure.imonitor.user.request.UnblockUserForCommunityRequest;
import com.dure.imonitor.user.request.UpdateCalenderRemainderForUserRequest;
import com.dure.imonitor.user.request.UpdateChatHistoryOnGroupUsingUserIdRequest;
import com.dure.imonitor.user.request.UpdateChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.UpdateGLobalForumUserRequest;
import com.dure.imonitor.user.request.UpdateIsActiveFlagsRequest;
import com.dure.imonitor.user.request.UpdateProfileRequest;
import com.dure.imonitor.user.request.UpdateQuestionResponsesRequest;
import com.dure.imonitor.user.request.UpdateUserDetailsForBotRequest;
import com.dure.imonitor.user.request.UpdateUserProfileCompletionStatusRequest;
import com.dure.imonitor.user.request.UpdateUserRegistrationQuestionIdsRequest;
import com.dure.imonitor.user.request.UpdateUserRoleRequest;
import com.dure.imonitor.user.request.UpdatefcmIdForUserRequest;
import com.dure.imonitor.user.request.UserApprovalStatusRequest;
import com.dure.imonitor.user.response.AddApplicantForBroadcastMessageResponse;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.response.AddCalenderRemainderForUserResponse;
import com.dure.imonitor.user.response.AddChatHistoryOnGroupUsingUserIdResponse;
import com.dure.imonitor.user.response.AddChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.AssistedUsersFromPayloadResponse;
import com.dure.imonitor.user.response.CheckIfForumChatIsApprovedResponse;
import com.dure.imonitor.user.response.CommunityExcelGenerationResponse;
import com.dure.imonitor.user.response.GetAllIndicatorInfoByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.GetBroadcastMessagesByCommunityIdAndUserIdResponse;
import com.dure.imonitor.user.response.GetCalenderRemaindersForUserAppResponse;
import com.dure.imonitor.user.response.GetCalenderRemaindersForUserResponse;
import com.dure.imonitor.user.response.GetChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.GetCihrUserDataTableResponse;
import com.dure.imonitor.user.response.GetCihrUserTrendChartResponse;
import com.dure.imonitor.user.response.GetCohortCountResponse;
import com.dure.imonitor.user.response.GetCohortCountUserWiseResponse;
import com.dure.imonitor.user.response.GetCommunityListForUserResponse;
import com.dure.imonitor.user.response.GetCountryListResponse;
import com.dure.imonitor.user.response.GetFacilityListResponse;
import com.dure.imonitor.user.response.GetForumGroupMsgCountForUserByCommunityIdResponse;
import com.dure.imonitor.user.response.GetProvinceDistrictListResponse;
import com.dure.imonitor.user.response.GetRegAdminByCommunityIdResponse;
import com.dure.imonitor.user.response.GetReportedUserListResponse;
import com.dure.imonitor.user.response.GetRoleTypeListforVoiceBotCustomResponse;
import com.dure.imonitor.user.response.GetRoleTypeListforVoiceBotProductResponse;
import com.dure.imonitor.user.response.GetTrendChartSummaryResponse;
import com.dure.imonitor.user.response.GetUnaidsDashboarOverviewCounterseResponse;
import com.dure.imonitor.user.response.GetUniqueUserDataChannelWiseResponse;
import com.dure.imonitor.user.response.GetUserCountForDashboardResponse;
import com.dure.imonitor.user.response.GetUserDetailsForBotResponse;
import com.dure.imonitor.user.response.GetUserIdReferredDataResponse;
import com.dure.imonitor.user.response.GetUserIndicatorQuestionMappingResponse;
import com.dure.imonitor.user.response.GetUserListByHealthWorkerIdResponse;
import com.dure.imonitor.user.response.GetUserProfileResponse;
import com.dure.imonitor.user.response.GetUserRegistrationAnalysisByChannelTypeResponse;
import com.dure.imonitor.user.response.GetUserRegistrationInfoByUserIdResponse;
import com.dure.imonitor.user.response.GetUserRegistrationListResponse;
import com.dure.imonitor.user.response.GetUserStatusResponse;
import com.dure.imonitor.user.response.GetUsersByCommunityIdResponse;
import com.dure.imonitor.user.response.GetVoiceBotInfoForUserResponse;
import com.dure.imonitor.user.response.ListApplicantChatApprovalResponse;
import com.dure.imonitor.user.response.LuckyDrawResponse;
import com.dure.imonitor.user.response.SearchUserByNameResponse;
import com.dure.imonitor.user.response.UpdateCalenderRemainderForUserResponse;
import com.dure.imonitor.user.response.UpdateChatHistoryOnGroupUsingUserIdResponse;
import com.dure.imonitor.user.response.UpdateChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.UpdateUserStatusCIHRResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

public interface UserService {

	AddApplicantResponse addApplicant(AddApplicantRequest addApplicantRequest, UserDTO userDTO);

	List<GetApplicantByCommunityIdResponse> getApplicantByCommunityId(
			GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest, UserDTO userDTO);

	AddApplicantResponse checkIfApplicantExists(ApplicantIfExistRequest applicantIfExists, UserDTO userDTO);

	GetUserProfileResponse getUserProfile(GetUserProfileRequest getUserProfileRequest, UserDTO userDTO);

	GetUserProfileResponse updateUserProfile(UpdateProfileRequest updateProfileRequest, UserDTO userDTO);

	List<GetApplicantByFilterResponse> getApplicantByFilter(GetApplicantByFilterRequest getApplicantByFilterRequest,
			UserDTO userDTO);

	List<GetProvinceDistrictListResponse> getProvinceDistrictList(
			GetProvinceDistrictListRequest getProvinceDistrictListRequest, UserDTO userDTO);

	CheckIfForumChatIsApprovedResponse checkIfForumchatIsApproved(
			CheckForumChatIsApprovedRequest checkForumChatIsApprovedRequest, UserDTO userDTO);

	ListApplicantChatApprovalResponse getListApplicantForChatApproval(
			ListApplicantChatApprovalRequest listApplicantChatApprovalRequest, UserDTO userDTO);

	String approveApplicantForForumChat(ApproveApplicantForForumChatRequest approveApplicantForForumChatRequest,
			UserDTO userDTO);

	GetUserCountForDashboardResponse getUserCountForDashboard(
			GetUserCountForDashboardRequest getUserCountForDashboardRequest, UserDTO userDTO);

	List<GetChatHistoryUsingUserIdResponse> getChatHistoryUsingUserId(
			GetChatHistoryUsingUserIdRequest getChatHistoryUsingUserIdRequest, UserDTO userDTO);

	AddChatHistoryUsingUserIdResponse addChatHistoryUsingUserId(
			AddChatHistoryUsingUserIdRequest addChatHistoryUsingUserIdRequest, UserDTO userDTO);

	UpdateChatHistoryUsingUserIdResponse updateChatHistoryUsingUserId(
			UpdateChatHistoryUsingUserIdRequest updateChatHistoryUsingUserIdRequest, UserDTO userDTO);

	List<GetCountryListResponse> getCountryList(GetCountryListRequest getCountryListRequest, UserDTO userDTO);

	String forgotPassword(ForgotPasswordRequest forgotPasswordRequest, UserDTO userDTO);

	String resetPassword(ResetPasswordRequest resetPasswordRequest, UserDTO userDTO);

	LoginResponse userLogin(LoginRequest loginRequest, UserDTO userDTO);

	GetAllIndicatorInfoByCommunityIdResponse getAllIndicatorInfoByCommunityId(
			GetAllIndicatorInfoByCommunityIdRequest getAllIndicatorInfoByCommunityIdRequest, UserDTO userDTO);

	GetFacilityListResponse getFacilityList(GetFacilityListRequest getFacilityListRequest, UserDTO userDTO);

	AddApplicantForBroadcastMessageResponse addApplicantForBroadcastMessage(
			AddApplicantForBroadcastMessageRequest addApplicantForBroadcastMessageRequest, UserDTO userDTO);

	List<GetBroadcastMessagesByCommunityIdAndUserIdResponse> getBroadcastMessagesByCommunityIdAndUserId(
			GetBroadcastMessagesByCommunityIdAndUserIdRequest getBroadcastMessagesByCommunityIdAndUserIdRequest,
			UserDTO userDTO);

	String addUserForCommunity(AddUserForCommunityRequest addUserForCommunityRequest, UserDTO userDTO);

	String updateUserRole(UpdateUserRoleRequest updateUserRoleRequest, UserDTO userDTO);

	String inactiveUser(InactiveUserRequest inactiveUserRequest, UserDTO userDTO);

	String bulkUserRegistration(BulkApplicantRegistrationRequest bulkApplicantRegistrationRequest, UserDTO userDTO);

	List<GetCommunityListForUserResponse> getCommunityListForUser(
			GetCommunityListForUserRequest getCommunityListForUserRequest, UserDTO userDTO);

	String updatefcmIdForUser(UpdatefcmIdForUserRequest updatefcmIdForUserRequest, UserDTO userDTO);

	List<GetUsersByCommunityIdResponse> getUsersByCommunityId(
			@Valid GetUsersByCommunityIdRequest getUsersByCommunityIdRequest, UserDTO userDTO);

	String deleteUser(DeleteUserRequest deleteUserRequest, UserDTO userDTO);

	GetCalenderRemaindersForUserResponse getCalenderRemaindersForUser(
			@Valid GetCalenderRemaindersForUserRequest getCalenderRemaindersForUserRequest, UserDTO userDTO);

	AddCalenderRemainderForUserResponse addCalenderRemainderForUser(
			AddCalenderRemainderForUserRequest addCalenderRemainderForUserRequest, UserDTO userDTO);

	UpdateCalenderRemainderForUserResponse updateCalenderRemainderForUser(
			UpdateCalenderRemainderForUserRequest updateCalenderRemainderForUserRequest, UserDTO userDTO);

	GetCalenderRemaindersForUserAppResponse getCalenderRemaindersForUserApp(
			@Valid GetCalenderRemaindersForUserAppRequest getCalenderRemaindersForUserAppRequest, UserDTO userDTO);

	User getUserByPhoneNumber(String communityId, String phoneNumber);
	User getUserById(Long id);

	void updateUser(User user);

	List<User> getUsersBycommunity(String communityId);

	List<GetForumGroupMsgCountForUserByCommunityIdResponse> getForumGroupMsgCountForUser(
			GetForumGroupMsgCountForUserByCommunityIdRequest getForumGroupMsgCountForUserByCommunityIdRequest,
			UserDTO userDTO);

	List<AddChatHistoryOnGroupUsingUserIdResponse> addChatHistoryOnGroupUsingUserId(
			AddChatHistoryOnGroupUsingUserIdRequest addChatHistoryOnGroupUsingUserIdRequest, UserDTO userDTO);

	List<UpdateChatHistoryOnGroupUsingUserIdResponse> updateChatHistoryOnGroupUsingUserId(
			UpdateChatHistoryOnGroupUsingUserIdRequest updateChatHistoryOnGroupUsingUserIdRequest, UserDTO userDTO);

	List<GetUserRegistrationListResponse> getUserRegistrationList(
			@Valid GetUserRegistrationListRequest getUserRegistrationListRequest, UserDTO userDTO);

	List<MasterCountry> getMasterCountryName(UserDTO userDTO);

	List<MasterProvince> getMasterProvinceNames(
			GetMasterProvinceNamesRequest getMasterProvinceNameUsingCountryIdRequest, UserDTO userDTO);

	List<MasterCity> getMasterCityNames(GetMasterCityNamesRequest getMasterCityNamesRequest, UserDTO userDTO);

	String updateUserDetailsForBot(UpdateUserDetailsForBotRequest updateUserDetailsForBotRequest, UserDTO userDTO);

	GetUserDetailsForBotResponse getUserDetailsForBot(GetUserDetailsForBotRequest getUserDetailsForBotRequest,
			UserDTO userDTO);

	String sendMailUtility(MailBodyRequest mailBodyRequest,UserDTO userDTO);



	String ResetPin(ResetPinRequest resetPinRequest, UserDTO userDTO);

	User getPatientByUserId(@Valid GetPatientByUserIdRequest getPatientByUserIdRequest, UserDTO userDTO);
	
	List<User> getApplicantsByHealthWorkerId(GetApplicantsByHealthWorkerIdRequest getApplicantsByHealthWorkerIdRequest, UserDTO userDTO);

	GetUserRegistrationAnalysisByChannelTypeResponse GetUserRegistrationAnalysisByChannelType(
			GetUserRegistrationAnalysisByChannelTypeRequest getUserRegistrationAnalysisByChannelTypeRequest,
			UserDTO userDTO);

	GetVoiceBotInfoForUserResponse GetVoiceBotInfoForUser(GetVoiceBotInfoForUserRequest getVoiceBotInfoForUserRequest, UserDTO userDTO);
	
	String SelectRoleTypeforProduct(SelectRoleTypeforProductRequest selectRoleTypeforBotRequest, UserDTO userDTO);

	String SelectRoleTypeforCustom(SelectRoleTypeforCustomRequest selectRoleTypeforBotRequest, UserDTO userDTO);

	GetRoleTypeListforVoiceBotProductResponse GetRoleTypeListforVoiceBotProduct(
			GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest, UserDTO userDTO);

	GetRoleTypeListforVoiceBotCustomResponse GetRoleTypeListforVoiceBotCustom(
			GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest, UserDTO userDTO);

	User getUserBySocialUUID(String communityId, String socialUUID);

	String getUserDetailsUsingFromNumber(String communityId, String phoneNumber);

	String changeRoleTypeUsingCommunityId(ChangeRoleTypeUsingCommunityIdRequest changeRoleTypeUsingCommunityIdRequest,
			UserDTO userDTO);
	
	List<SearchUserByNameResponse> searchUserByName(SearchUserByNameRequest searchUserByNameRequest, UserDTO userDTO);
	
	String updateUserProfileCompletionStatus(UpdateUserProfileCompletionStatusRequest updateUserProfileCompletionStatusRequest,UserDTO userDTO);
	
	CommunityExcelGenerationResponse communityExcelGeneration(CommunityExcelGenerationRequest communityExcelGenerationRequest , UserDTO userDTO);

	String setUserAppVersion(SetUserAppVersionRequest setUserAppVersionRequest, UserDTO userDTO);

	String getUserAppVersion(GetUserAppVersionRequest getUserAppVersionRequest, UserDTO userDTO);

	GetUserListByHealthWorkerIdResponse getUserListByHealthWorkerId(
			GetUserListByHealthWorkerIdRequest getUserListByHealthWorkerIdRequest, UserDTO userDTO);

	GetUserRegistrationInfoByUserIdResponse getUserRegistrationInfoByUserId(
			@Valid GetUserRegistrationInfoByUserIdRequest getUserRegistrationInfoByUserIdRequest, UserDTO userDTO);

	String removeOldUsersChatData(UserDTO userDTO);

	Integer getApplicantSize(GetApplicantByFilterRequest getApplicantByFilterRequest, UserDTO userDTO);

	String addUserForLiveChat(AddUserForLiveChatRequest addUserForLiveChatRequest, UserDTO userDTO);

	UserForLiveChat getUserForLiveChatList(GetUserForLiveChatListRequest getUserForLiveChatListRequest,
			UserDTO userDTO);

	AddApplicantResponse exteralUserLogin(ApplicantIfExistRequest applicantIfExists, UserDTO userDTO);

	List<GetUsersByCommunityIdResponse> getUsersByCommunityIdWithRegistrationFilter(
			@Valid GetUsersByCommunityIdWithRegistrationFilterRequest getUsersByCommunityIdWithRegistrationFilterRequest,
			UserDTO userDTO);

	String updateUserRegistrationQuestionIds(
			@Valid UpdateUserRegistrationQuestionIdsRequest updateUserRegistrationQuestionIdsRequest, UserDTO userDTO);


	List<GetApplicantByCommunityIdResponse> getApplicantByCommunityIdWithRegistrationFilter(
			@Valid GetApplicantByCommunityIdWithRegistrationFilterRequest getApplicantByCommunityIdWithRegistrationFilterRequest,
			UserDTO userDTO);

	String updateIsActiveFlags(@Valid @NotNull UpdateIsActiveFlagsRequest updateIsActiveFlagsRequest, UserDTO userDTO);


	List<RegistrationQuestions> getRegistrationQuestionsByRegistrationQuestionId(String communityId, Integer questionId,
			Long language);

	List<RegistrationDependentQuestions> getRegistrationDependentQuestionsByQuestionId(Long questionId,
			Long languageId);

	UserRegistrationInfo getExistingData(Long userId, TwilioRequestResponse twilioRequest);

	RegistrationDependentQuestions getRegistrationSubQuestionId(Integer questionId, String response, Long languageId,Long dependentSubQuestionId);

	UserRegistrationInfo updateUserRegistrationData(UserRegistrationInfo lastUserRegistration);

	String unblockUserForCommunity(@Valid @NotNull UnblockUserForCommunityRequest unblockUserForCommunityRequest,
			UserDTO userDTO);

	GetUserStatusResponse getUserStatus(@Valid @NotNull GetUserStatusRequest getUserStatusRequest, UserDTO userDTO);

	List<RegistrationDependentQuestions> getRegistrationDependentQuestionsByQuestionIdAndDependentSubQuestionIdAndSelectedOption(
			Long questionId,Long dependentSubQuestionId,String response, Long languageId);

	 List<GetCohortCountResponse> getCohortCount(@Valid @NotNull GetCohortCountRequest getCohortCountRequest, UserDTO userDTO);

	List<GetCohortCountUserWiseResponse> getCohortCountUserWise(
			@Valid @NotNull GetCohortCountUserWiseRequest getCohortCountUserWiseRequest, UserDTO userDTO);

	GetUnaidsDashboarOverviewCounterseResponse getUnaidsDashboarOverviewCounters(
			@Valid @NotNull GetUnaidsDashboarOverviewCounterseRequest getUnaidsDashboarOverviewCountersRequest,
			UserDTO userDTO);


	Integer getLastActive30Days(LastActive30DaysRequest lastActive30DaysRequest,
			UserDTO userDTO);

	List<User> getHealthWorkerByCommunityIdRequest(
			@Valid @NotNull GetHealthWorkerByCommunityIdRequest getHealthWorkerByCommunityIdRequest, UserDTO userDTO);

	String approveUser(@Valid @NotNull ApproveUserRequest approveUserRequest, UserDTO userDTO);

	String updateNotificationIndicators(@Valid @NotNull GetUserProfileRequest updateNotificationIndicators,
			UserDTO userDTO);

	String declineUser(@Valid @NotNull DeclineUserRequest declineUserRequest, UserDTO userDTO);

	String userApprovalStatus(@Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest, UserDTO userDTO);
	
	String userNameCheck(@Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest, UserDTO userDTO);

	GetUniqueUserDataChannelWiseResponse getUniqueUserDataChannelWise(
			GetUniqueUserDataChannelWiseRequest getUniqueUserDataChannelWiseRequest, UserDTO userDTO);

	Integer getApplicantCountByCommunityId(@Valid GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest,
			UserDTO userDTO);

	String dataAggregationForUser(
			DataAggregationForUserRequest dataAggregationForUserRequest, UserDTO userDTO);

	String addUpdateUserIndicatorQuestionMapping(
			AddUpdateUserIndicatorQuestionMappingRequest addUpdateUserIndicatorQuestionMappingRequest, UserDTO userDTO);

	GetUserIndicatorQuestionMappingResponse getUserIndicatorQuestionMapping(
			GetUserIndicatorQuestionMappingRequest getUserIndicatorQuestionMappingRequest, UserDTO userDTO);

	UpdateUserStatusCIHRResponse updateUserStatusCIHR(UpdateUserStatusCIHRRequest updateUserStatusCIHRRequest,
			UserDTO userDTO);

	GetCihrUserDataTableResponse getCihrUserDataTable(GetCihrUserDataTableRequest getCihrUserDataTableRequest,
			UserDTO userDTO);

	GetCihrUserTrendChartResponse getCihrUserTrendChart(GetCihrUserTrendChartRequest getCihrUserTrendChartRequest,
			UserDTO userDTO);

	List<GetReportedUserListResponse> getReportedUserList(GetReportedUserListRequest getReportedUserListtRequest,
			UserDTO userDTO);

	String changeUserRegistrationMapping(ChangeUserRegistrationMappingRequest changeUserRegistrationMappingRequest,
			UserDTO userDTO);

	Map<String, Integer> getMonthWiseUsersCount(GetMonthWiseUsersCountRequest getMonthWiseUsersCountRequest);

	GetTrendChartSummaryResponse getTrendChartSummary(GetTrendSummaryChartRequest getTrendSummaryChartRequest);

	User save(User user);

	JSONArray getUserByUsername(AddUserForCommunityRequest addUserForCommunityRequest);

	/*GetUserCountCountWiseByCommunityIdResponse getUserCountCountWiseByCommunityId(
			@Valid @NotNull GetUserCountCountWiseByCommunityIdRequest getUserCountCountWiseByCommunityIdRequest,
			UserDTO userDTO);*/

	String skippedFlagUpdate(SkippedFlagUpdate skippedFlagUpdate);

	AssistedUsersFromPayloadResponse addAssistedUsersFromPayload(AddOfflineAssistedUsersRequest addOfflineAssistedUsersRequest,
			UserDTO userDTO);


	LuckyDrawResponse selectLuckyDrawUser(LuckyDrawRequest luckydrawRequest);
	
	String updateGlobalForumUser(UpdateGLobalForumUserRequest updateUserRequest, UserDTO userDTO);

	GetUserIdReferredDataResponse getUserIdReferredData(GetUserIdReferredDataRequest getUserIdReferredDataRequest,
			UserDTO userDTO);

	List<User> getChildUserofIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser, UserDTO userDTO);

	JSONObject checkIfIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser);
	
	JSONObject validateIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser);


	List<GetRegAdminByCommunityIdResponse> getRegAdminByCommunityId(GetRegAdminByCommunityRequest getRegAdminByCommunityRequest, ResponseDTO<List<GetRegAdminByCommunityIdResponse>> responseDTO);

	String updateQuestionResponses(@RequestParam  UpdateQuestionResponsesRequest request);

	CommunityExcelGenerationResponse CommunityLineListAndReportLineListExcelGeneration(
			CommunityExcelGenerationRequest communityExcelGenerationRequest, UserDTO userDTO);
	
	String resetAllDailyFlags(String communityId);
	
	JSONObject updateUserRoleBasedonRegistration(CheckSurveyBasedOnRegistration userCheckForIndexUser);

	BulkUserUploadResponse processUserUpload(MultipartFile file, String communityId);



	
}
