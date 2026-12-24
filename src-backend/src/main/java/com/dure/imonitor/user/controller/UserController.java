package com.dure.imonitor.user.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.core.config.DownloadInputStreamResource;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.master.model.MasterCity;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.user.dto.BulkUserUploadResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserForLiveChat;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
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
import com.dure.imonitor.user.request.EmergencyContactsRequest;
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
import com.dure.imonitor.user.request.GetUserActivityRequest;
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
import com.dure.imonitor.user.request.UserActivityExcelGenerationRequest;
import com.dure.imonitor.user.request.UserApprovalStatusRequest;
import com.dure.imonitor.user.request.UserCheckInRequest;
import com.dure.imonitor.user.request.UserCheckoutRequest;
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
import com.dure.imonitor.user.response.GetUserActivityResponse;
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
import com.dure.imonitor.user.response.UserActivityExcelGenerationResponse;
import com.dure.imonitor.user.service.UserActivityService;
import com.dure.imonitor.user.service.UserService;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@RestController
@RequestMapping("/v1.0/user")
public class UserController {

	private static final Logger logger = LogManager.getLogger(UserController.class);

	//TODO: Need to uncomment once Token is Generated
	/*@Autowired
	private TokenManager tokenManager;*/
	
	@Autowired
	private UserService userService;
	
	@Autowired
    private DownloadInputStreamResource downloadInputStreamResource;
	
	@Autowired
	private UserActivityService userActivityService;

	@PostMapping("/addApplicant")
	public ResponseDTO<AddApplicantResponse> addApplicant(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody AddApplicantRequest addApplicantRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addApplicant method");

		ResponseDTO<AddApplicantResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.addApplicant(addApplicantRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/updateSkippedFlag")
	public ResponseDTO<String> addApplicant(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody SkippedFlagUpdate skippedFlagUpdate,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updatSkippedFlag method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.skippedFlagUpdate(skippedFlagUpdate));
			responseDTO.setMessage("Skipped Flag updated");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/getApplicantByCommunityId")
	public ResponseDTO<List<GetApplicantByCommunityIdResponse>> getApplicantByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getApplicantByCommunityId method");

		ResponseDTO<List<GetApplicantByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetApplicantByCommunityIdResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getApplicantByCommunityId(getApplicantByCommunityIdRequest, userDTO));
			responseDTO.setDataSize(userService.getApplicantCountByCommunityId(getApplicantByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	
	@PostMapping("/checkIfApplicantExists")
	public ResponseDTO<AddApplicantResponse> checkIfApplicantExists(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  ApplicantIfExistRequest applicantIfExists,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside checkIfExistsApplicant method");

		ResponseDTO<AddApplicantResponse> responseDTO = new ResponseDTO<AddApplicantResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.checkIfApplicantExists(applicantIfExists, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getUserProfile")
	public ResponseDTO<GetUserProfileResponse> getUserProfile(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  GetUserProfileRequest getUserProfileRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserProfile method");

		ResponseDTO<GetUserProfileResponse> responseDTO = new ResponseDTO<GetUserProfileResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getUserProfile(getUserProfileRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_PROFILE_DETAILS);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/updateUserProfile")
	public ResponseDTO<GetUserProfileResponse> updateUserProfile(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  UpdateProfileRequest updateProfileRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updateUserProfile method");

		ResponseDTO<GetUserProfileResponse> responseDTO = new ResponseDTO<GetUserProfileResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.updateUserProfile(updateProfileRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_PROFILE_UPDATE);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getApplicantByFilter")
	public ResponseDTO<List<GetApplicantByFilterResponse>> getApplicantByFilter( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetApplicantByFilterRequest getApplicantByFilterRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getApplicantByFilter method");

		ResponseDTO<List<GetApplicantByFilterResponse>> responseDTO = new ResponseDTO<List<GetApplicantByFilterResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getApplicantByFilter(getApplicantByFilterRequest, userDTO));
			responseDTO.setDataSize(userService.getApplicantSize(getApplicantByFilterRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getProvinceDistrictList")
	public ResponseDTO<List<GetProvinceDistrictListResponse>> getProvinceDistrictList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody GetProvinceDistrictListRequest getProvinceDistrictListRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getProvinceDistrictList method");

		ResponseDTO<List<GetProvinceDistrictListResponse>> responseDTO = new ResponseDTO<List<GetProvinceDistrictListResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getProvinceDistrictList(getProvinceDistrictListRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_PROVINCE_DISTRICT_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/checkIfForumchatIsApproved")
	public ResponseDTO<CheckIfForumChatIsApprovedResponse> checkIfForumchatIsApproved( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  CheckForumChatIsApprovedRequest CheckForumChatIsApprovedRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside checkIfForumchatIsApproved method");

		ResponseDTO<CheckIfForumChatIsApprovedResponse> responseDTO = new ResponseDTO<CheckIfForumChatIsApprovedResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.checkIfForumchatIsApproved(CheckForumChatIsApprovedRequest, userDTO));
			responseDTO.setMessage(AppMessages.USER_FORUM_CHAT_APPROVED_STATUS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getListApplicantForChatApproval")
	public ResponseDTO<ListApplicantChatApprovalResponse> getListApplicantForChatApproval( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  ListApplicantChatApprovalRequest listApplicantChatApprovalRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getListApplicantForChatApproval method");

		ResponseDTO<ListApplicantChatApprovalResponse> responseDTO = new ResponseDTO<ListApplicantChatApprovalResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getListApplicantForChatApproval(listApplicantChatApprovalRequest, userDTO));
			responseDTO.setMessage(AppMessages.USER_FORUM_CHAT_APPROVED_STATUS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/approveApplicantForForumChat")
	public ResponseDTO<String> approveApplicantForForumChat( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody  ApproveApplicantForForumChatRequest approveApplicantForForumChatRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside approveApplicantForForumChat method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.approveApplicantForForumChat(approveApplicantForForumChatRequest, userDTO));
			responseDTO.setMessage(AppMessages.USER_FORUM_CHAT_APPROVED_STATUS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getUserCountForDashboard")
	public ResponseDTO<GetUserCountForDashboardResponse> getUserCountForDashboard(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetUserCountForDashboardRequest getUserCountForDashboardRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserCountForDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetUserCountForDashboardResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.getUserCountForDashboard(getUserCountForDashboardRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	

	@PostMapping("/getChatHistoryUsingUserId")
	public ResponseDTO<List<GetChatHistoryUsingUserIdResponse>> getChatHistoryUsingUserId(
			@RequestBody GetChatHistoryUsingUserIdRequest getChatHistoryUsingUserIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getChatHistoryUsingUserId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetChatHistoryUsingUserIdResponse>> responseDTO = new ResponseDTO<List<GetChatHistoryUsingUserIdResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.getChatHistoryUsingUserId(getChatHistoryUsingUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/addChatHistoryUsingUserId")
	public ResponseDTO<AddChatHistoryUsingUserIdResponse> addChatHistoryUsingUserId(
			@RequestBody AddChatHistoryUsingUserIdRequest addChatHistoryUsingUserIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addChatHistoryUsingUserId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<AddChatHistoryUsingUserIdResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.addChatHistoryUsingUserId(addChatHistoryUsingUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/updateChatHistoryUsingUserId")
	public ResponseDTO<UpdateChatHistoryUsingUserIdResponse> updateChatHistoryUsingUserId(
			@RequestBody UpdateChatHistoryUsingUserIdRequest updateChatHistoryUsingUserIdRequest,
			HttpServletResponse httpServletResponse) {

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<UpdateChatHistoryUsingUserIdResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.updateChatHistoryUsingUserId(updateChatHistoryUsingUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }

	@PostMapping("/forgotPassword")
	public ResponseDTO<String> forgotPassword(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody ForgotPasswordRequest forgotPasswordRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside forgotPassword method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.forgotPassword(forgotPasswordRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_FORGOT_PASSWORD_EMAIL_LINK);
			httpStatusCode = HttpStatus.OK.value();
  } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

  }
	
	
	@PostMapping("/getCountryList")
	public ResponseDTO<List<GetCountryListResponse>> getCountryList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody GetCountryListRequest getCountryListRequest,
																							HttpServletResponse httpServletResponse) {
		logger.info("UserController - Inside getCountryList method");

		ResponseDTO<List<GetCountryListResponse>> responseDTO = new ResponseDTO<List<GetCountryListResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getCountryList(getCountryListRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_COUNTRY_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

	}
	

	@PostMapping("/resetPassword")
	public ResponseDTO<String> resetPassword(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody ResetPasswordRequest resetPasswordRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside resetPassword method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
    int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

      responseDTO.setData(userService.resetPassword(resetPasswordRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_PASSWORD_RESET);

			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/userLogin")
	public ResponseDTO<LoginResponse> userLogin(@RequestBody LoginRequest loginRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside userLogin method");

		ResponseDTO<LoginResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.userLogin(loginRequest, userDTO));
			responseDTO.setMessage(AppMessages.LOGIN_SUCCESS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getAllIndicatorInfoByCommunityId")
	public ResponseDTO<GetAllIndicatorInfoByCommunityIdResponse> getAllIndicatorInfoByCommunityId(@RequestBody GetAllIndicatorInfoByCommunityIdRequest getAllIndicatorInfoByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getAllIndicatorInfoByCommunityId method");

		ResponseDTO<GetAllIndicatorInfoByCommunityIdResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getAllIndicatorInfoByCommunityId(getAllIndicatorInfoByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.INDICATOR_INFO_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getFacilityList")
	public ResponseDTO<GetFacilityListResponse> getFacilityList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody GetFacilityListRequest getFacilityListRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getFacilityList method");

		ResponseDTO<GetFacilityListResponse> responseDTO = new ResponseDTO<GetFacilityListResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getFacilityList(getFacilityListRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_FACILITY_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addApplicantForBroadcastMessage")
	public ResponseDTO<AddApplicantForBroadcastMessageResponse> addApplicantForBroadcastMessage(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody AddApplicantForBroadcastMessageRequest addApplicantForBroadcastMessageRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addApplicant method");

		ResponseDTO<AddApplicantForBroadcastMessageResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.addApplicantForBroadcastMessage(addApplicantForBroadcastMessageRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SENT);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getBroadcastMessagesByCommunityIdAndUserId")
	public ResponseDTO<List<GetBroadcastMessagesByCommunityIdAndUserIdResponse>> getBroadcastMessagesByCommunityIdAndUserId(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody GetBroadcastMessagesByCommunityIdAndUserIdRequest getBroadcastMessagesByCommunityIdAndUserIdRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addApplicant method");

		ResponseDTO<List<GetBroadcastMessagesByCommunityIdAndUserIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getBroadcastMessagesByCommunityIdAndUserId(getBroadcastMessagesByCommunityIdAndUserIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SENT_BY_USER_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addUserForCommunity")
	public ResponseDTO<String> addUserForCommunity(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody AddUserForCommunityRequest addUserForCommunityRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addUserForCommunity method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.addUserForCommunity(addUserForCommunityRequest, userDTO));
			responseDTO.setSuggested_replies(userService.getUserByUsername(addUserForCommunityRequest));
			responseDTO.setMessage(DashboardMessages.MSG_ADD_USER_FOR_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
  } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

  }

	@PostMapping("/updateUserRole")
	public ResponseDTO<String> updateUserRole(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  UpdateUserRoleRequest updateUserRoleRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updateUserRole method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.updateUserRole(updateUserRoleRequest, userDTO));
			responseDTO.setMessage(AppMessages.MS_USER_ROLE_UPDATE);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/inactiveUser")
	public ResponseDTO<String> inactiveUser(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  InactiveUserRequest inactiveUserRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside inactiveUser method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.inactiveUser(inactiveUserRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.USER_INACTIVATION);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteUser")
	public ResponseDTO<String> deleteUser(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  DeleteUserRequest deleteUserRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside deleteUser method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.deleteUser(deleteUserRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.USER_DELETION);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/bulkUserRegistration")
	public ResponseDTO<String> bulkUserRegistration(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody BulkApplicantRegistrationRequest bulkApplicantRegistrationRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside bulkUserRegistration method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.bulkUserRegistration(bulkApplicantRegistrationRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	/// OneImpact-Pakistan User Forget Password Functionality
	
	@PostMapping("/getCommunityListForUser")
	public ResponseDTO<List<GetCommunityListForUserResponse>> getCommunityListForUser(
			@RequestBody GetCommunityListForUserRequest getCommunityListForUserRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getCommunityListForUser method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<GetCommunityListForUserResponse>> responseDTO = new ResponseDTO<List<GetCommunityListForUserResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getCommunityListForUser(getCommunityListForUserRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_COMMUNITY_LIST_FOR_USER);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/updatefcmIdForUser")
	public ResponseDTO<String> updatefcmIdForUser(
			@RequestBody UpdatefcmIdForUserRequest updatefcmIdForUserRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updatefcmIdForUser method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.updatefcmIdForUser(updatefcmIdForUserRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_USER_FCMID_UPDATED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	

	
	///// changes by rahul forum chat
	
	@PostMapping("/getUsersByCommunityId")
	public ResponseDTO<List<GetUsersByCommunityIdResponse>> getUsersByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetUsersByCommunityIdRequest getUsersByCommunityIdRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getApplicantByCommunityId method");

		ResponseDTO<List<GetUsersByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetUsersByCommunityIdResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getUsersByCommunityId(getUsersByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
      } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/test")
	public ResponseDTO<JSONArray> test(
			@RequestBody List<UserRegistrationInfo> infoList,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside test method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

		Map<Integer,String> optionMap = new HashMap<Integer,String>();
		
		optionMap.put(1, "RHC Bucheki ");
		optionMap.put(2, "RHC Rehanwala ");
		optionMap.put(3, "RHC Warburton ");
		optionMap.put(4, "RHC Bara Ghar ");
		optionMap.put(5, "RHC More-Khunda ");
		optionMap.put(6, "RHC Syed Wala ");

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			JSONArray arr = new JSONArray();

			JSONObject responseObject = new JSONObject();
			for(UserRegistrationInfo userRegistrationInfo : infoList) {

					responseObject = new JSONObject();

				responseObject.put("userId", userRegistrationInfo.getUserId());

				RegistrationInfoList registrationinfo = userRegistrationInfo.getRegistrationInfoList();
				
				RegistrationInfo registration = registrationinfo.getRegistrationInfo().get(0);
				
				if(registration.getDependentQuestionsList() != null) {
				List<RegistrationInfo> registrationInfoList	 = registration.getDependentQuestionsList();
					
					for(RegistrationInfo de : registrationInfoList) {
					
						if(de.getQuestionId().intValue() == 6) {
							
							responseObject.put("questionId", de.getQuestionId());
							responseObject.put("questionName", de.getName());
							
							Integer response = Integer.valueOf(de.getResponse().get(0));
							responseObject.put("response", optionMap.get(response));
						}
						
					}
					arr.add(responseObject);
					}
			}
			
			responseDTO.setData(arr);
			responseDTO.setMessage(DashboardMessages.MSG_USER_FCMID_UPDATED);
			httpStatusCode = HttpStatus.OK.value();
      } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getCalenderRemaindersForUser")
	public ResponseDTO<GetCalenderRemaindersForUserResponse> getCalenderRemaindersForUser( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetCalenderRemaindersForUserRequest getCalenderRemaindersForUserRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getCalenderRemaindersForUser method");

		ResponseDTO<GetCalenderRemaindersForUserResponse> responseDTO = new ResponseDTO<GetCalenderRemaindersForUserResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getCalenderRemaindersForUser(getCalenderRemaindersForUserRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CALENDER_REMAINDER);
			httpStatusCode = HttpStatus.OK.value();
      } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getCalenderRemaindersForUserApp")
	public ResponseDTO<GetCalenderRemaindersForUserAppResponse> getCalenderRemaindersForUserApp( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetCalenderRemaindersForUserAppRequest getCalenderRemaindersForUserAppRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getCalenderRemaindersForUserApp method");

		ResponseDTO<GetCalenderRemaindersForUserAppResponse> responseDTO = new ResponseDTO<GetCalenderRemaindersForUserAppResponse>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getCalenderRemaindersForUserApp(getCalenderRemaindersForUserAppRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_CALENDER_REMAINDER);
			httpStatusCode = HttpStatus.OK.value();
      } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addCalenderRemainderForUser")
	public ResponseDTO<AddCalenderRemainderForUserResponse> addCalenderRemainderForUser(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody AddCalenderRemainderForUserRequest addCalenderRemainderForUserRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addCalenderRemainderForUser method");

		ResponseDTO<AddCalenderRemainderForUserResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.addCalenderRemainderForUser(addCalenderRemainderForUserRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_ADD_APPLICANT_CALENDER_REMAINDER);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/updateCalenderRemainderForUser")
	public ResponseDTO<UpdateCalenderRemainderForUserResponse> updateCalenderRemainderForUser(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody UpdateCalenderRemainderForUserRequest updateCalenderRemainderForUserRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updateCalenderRemainderForUser method");

		ResponseDTO<UpdateCalenderRemainderForUserResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.updateCalenderRemainderForUser(updateCalenderRemainderForUserRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_APPLICANT_CALENDER_REMAINDER);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/saveEmergencyContacts")
	public ResponseDTO<String> saveEmergencyContacts(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody EmergencyContactsRequest emergencyContacts, HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside saveEmergencyContacts method");
		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);
		if (Objects.nonNull(userDTO)) {
			User user = userService.getUserById(emergencyContacts.getUserId());
			if (user.getProfile() == null)
				user.setProfile(new Profile());
			if (emergencyContacts.getEmergencyContacts() != null
					&& emergencyContacts.getEmergencyContacts().size() > 0) {
				user.getProfile().setEmergencyContacts(emergencyContacts.getEmergencyContacts());
				userService.updateUser(user);
			}
			responseDTO.setMessage(DashboardMessages.USER_EMERGENCYCONTACTS_UPDATED);
		} else {
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		return responseDTO;
	}

	@PostMapping("/getEmergencyContacts")
	public ResponseDTO<EmergencyContactsRequest> getEmergencyContacts(// @RequestHeader(value = "accessToken") String
																		// accessToken,
			@RequestBody EmergencyContactsRequest emergencyContacts, HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside saveEmergencyContacts method");
		ResponseDTO<EmergencyContactsRequest> responseDTO = new ResponseDTO<EmergencyContactsRequest>();
		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);
		if (Objects.nonNull(userDTO)) {
			User user = userService.getUserById(emergencyContacts.getUserId());
			if (user.getProfile() != null && user.getProfile().getEmergencyContacts() != null
					&& user.getProfile().getEmergencyContacts().size() > 0) {
				emergencyContacts.setEmergencyContacts(user.getProfile().getEmergencyContacts());
				responseDTO.setData(emergencyContacts);
			} else
				responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
		} else {
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		return responseDTO;
	}
	
	
	
	@PostMapping("/addChatHistoryOnGroupUsingUserId")
	public ResponseDTO<List<AddChatHistoryOnGroupUsingUserIdResponse>> addChatHistoryOnGroupUsingUserId(
			@RequestBody AddChatHistoryOnGroupUsingUserIdRequest addChatHistoryOnGroupUsingUserIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside addChatHistoryOnGroupUsingUserId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<AddChatHistoryOnGroupUsingUserIdResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.addChatHistoryOnGroupUsingUserId(addChatHistoryOnGroupUsingUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/updateChatHistoryOnGroupUsingUserId")
	public ResponseDTO<List<UpdateChatHistoryOnGroupUsingUserIdResponse>> updateChatHistoryOnGroupUsingUserId(
			@RequestBody UpdateChatHistoryOnGroupUsingUserIdRequest updateChatHistoryOnGroupUsingUserIdRequest,
			HttpServletResponse httpServletResponse) {

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<UpdateChatHistoryOnGroupUsingUserIdResponse>> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.updateChatHistoryOnGroupUsingUserId(updateChatHistoryOnGroupUsingUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	
	@PostMapping("/getForumGroupMsgCountForUserByCommunityId")
	public ResponseDTO<List<GetForumGroupMsgCountForUserByCommunityIdResponse>> getForumGroupMsgCountForUserByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetForumGroupMsgCountForUserByCommunityIdRequest getForumGroupMsgCountForUserByCommunityIdRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getForumGroupMsgCountForUserByCommunityId method");

		ResponseDTO<List<GetForumGroupMsgCountForUserByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetForumGroupMsgCountForUserByCommunityIdResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(userService.getForumGroupMsgCountForUser(getForumGroupMsgCountForUserByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();
      } else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}


	@PostMapping("/getUserRegistrationList")
	public ResponseDTO<List<GetUserRegistrationListResponse>> getUserRegistrationList( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetUserRegistrationListRequest getUserRegistrationListRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserRegistrationList method");

		ResponseDTO<List<GetUserRegistrationListResponse>> responseDTO = new ResponseDTO<List<GetUserRegistrationListResponse>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getUserRegistrationList(getUserRegistrationListRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	
	// Country Province Township ---->
	
	
	@PostMapping("/getMasterCountryName")
	public ResponseDTO<List<MasterCountry>> getMasterCountryName(
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getMasterCountryName method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterCountry>> responseDTO = new ResponseDTO<List<MasterCountry>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getMasterCountryName(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_MASTER_COUNTRY_NAMES);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getMasterProvinceNames")
	public ResponseDTO<List<MasterProvince>> getMasterProvinceNames(@RequestBody GetMasterProvinceNamesRequest getMasterProvinceNamesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getMasterProvinceNames method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterProvince>> responseDTO = new ResponseDTO<List<MasterProvince>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getMasterProvinceNames(getMasterProvinceNamesRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_MASTER_PROVINCE_NAMES);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getMasterCityNames")
	public ResponseDTO<List<MasterCity>> getMasterCityNames(@RequestBody GetMasterCityNamesRequest getMasterCityNamesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getMasterCityNames method");

		// TODO: Need to define logic for token generation 
		
		UserDTO userDTO = new UserDTO(); 

		ResponseDTO<List<MasterCity>> responseDTO = new ResponseDTO<List<MasterCity>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getMasterCityNames(getMasterCityNamesRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_MASTER_CITY_NAMES);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/updateUserDetailsForBot")
	public ResponseDTO<String> updateUserDetailsForBot(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  UpdateUserDetailsForBotRequest updateUserDetailsForBotRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside updateUserDetailsForBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.updateUserDetailsForBot(updateUserDetailsForBotRequest, userDTO));
			responseDTO.setMessage(AppMessages.UPDATE_USER_DETAILS_FOR_BOT);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getUserDetailsForBot")
	public ResponseDTO<GetUserDetailsForBotResponse> getUserDetailsForBot(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  GetUserDetailsForBotRequest getUserDetailsForBotRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserDetailsForBot method");

		ResponseDTO<GetUserDetailsForBotResponse> responseDTO = new ResponseDTO<GetUserDetailsForBotResponse>();

		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getUserDetailsForBot(getUserDetailsForBotRequest, userDTO));
			responseDTO.setMessage(AppMessages.USER_DETAILS_FOR_BOT);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/sendMailUtility")
	public ResponseDTO<String> sendMailUtility(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  MailBodyRequest mailBodyRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside sendMailUtility method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.sendMailUtility(mailBodyRequest, userDTO));
			responseDTO.setMessage(AppMessages.USER_SEND_MAIL);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PostMapping("/ResetPin")
	public ResponseDTO<String> ResetPin(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  ResetPinRequest resetPinRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside ResetPin method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.ResetPin(resetPinRequest, userDTO));
			responseDTO.setMessage(AppMessages.Pin_Reset);
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getPatientByUserId")
	public ResponseDTO<User> getPatientByUserId( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetPatientByUserIdRequest getPatientByUserIdRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getPatientByUserId method");

		ResponseDTO<User> responseDTO = new ResponseDTO<User>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getPatientByUserId(getPatientByUserIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getApplicantsByHealthWorkerId")
	public ResponseDTO<List<User>> getApplicantsByHealthWorkerId( //@RequestHeader(value = "accessToken") String accessToken,
																						   @RequestBody @Valid GetApplicantsByHealthWorkerIdRequest getApplicantsByHealthWorkerIdRequest,
																						   HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getApplicantsByHealthWorkerId method");

		ResponseDTO<List<User>> responseDTO = new ResponseDTO<List<User>>();
		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(userService.getApplicantsByHealthWorkerId(getApplicantsByHealthWorkerIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getUserRegistrationAnalysisByChannelType")
	public ResponseDTO<GetUserRegistrationAnalysisByChannelTypeResponse> GetUserRegistrationAnalysisByChannelType(@RequestBody GetUserRegistrationAnalysisByChannelTypeRequest getUserRegistrationAnalysisByChannelTypeRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside GetUserRegistrationAnalysisByChannelType method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetUserRegistrationAnalysisByChannelTypeResponse> responseDTO = new ResponseDTO<GetUserRegistrationAnalysisByChannelTypeResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.GetUserRegistrationAnalysisByChannelType(getUserRegistrationAnalysisByChannelTypeRequest,userDTO));
					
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

	@PostMapping("/SelectRoleTypeforProduct")
	public ResponseDTO<String> SelectRoleTypeforProduct(@RequestBody SelectRoleTypeforProductRequest selectRoleTypeforBotRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside selectRoleTypeforBot method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.SelectRoleTypeforProduct(selectRoleTypeforBotRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/SelectRoleTypeforCustom")
	public ResponseDTO<String> SelectRoleTypeforCustom(@RequestBody SelectRoleTypeforCustomRequest selectRoleTypeforBotRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside SelectRoleTypeforCustom method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 
				ResponseDTO<String> responseDTO = new ResponseDTO<String>();
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.SelectRoleTypeforCustom(selectRoleTypeforBotRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	

	@PostMapping("/getVoiceBotInfoForUser")
	public ResponseDTO<GetVoiceBotInfoForUserResponse> GetVoiceBotInfoForUser(@RequestBody GetVoiceBotInfoForUserRequest getVoiceBotInfoForUserRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside selectRoleTypeforBot method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetVoiceBotInfoForUserResponse> responseDTO = new ResponseDTO<GetVoiceBotInfoForUserResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.GetVoiceBotInfoForUser(getVoiceBotInfoForUserRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	@PostMapping("/GetRoleTypeListforVoiceBotProduct")
	public ResponseDTO<GetRoleTypeListforVoiceBotProductResponse> GetRoleTypeListforVoiceBotProduct(@RequestBody GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside selectRoleTypeforBot method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetRoleTypeListforVoiceBotProductResponse> responseDTO = new ResponseDTO<GetRoleTypeListforVoiceBotProductResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.GetRoleTypeListforVoiceBotProduct(getRoleTypeListforVoiceBotRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/GetRoleTypeListforVoiceBotCustom")
	public ResponseDTO<GetRoleTypeListforVoiceBotCustomResponse> GetRoleTypeListforVoiceBotCustom(@RequestBody GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside GetRoleTypeListforVoiceBotCustom method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<GetRoleTypeListforVoiceBotCustomResponse> responseDTO = new ResponseDTO<GetRoleTypeListforVoiceBotCustomResponse>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.GetRoleTypeListforVoiceBotCustom(getRoleTypeListforVoiceBotRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/changeRoleTypeUsingCommunityId")
	public ResponseDTO<String> changeRoleTypeUsingCommunityId(@RequestBody ChangeRoleTypeUsingCommunityIdRequest changeRoleTypeUsingCommunityIdRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside GetRoleTypeListforVoiceBotCustom method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.changeRoleTypeUsingCommunityId(changeRoleTypeUsingCommunityIdRequest,userDTO));
					
					responseDTO.setMessage(AppMessages.Mic_Enabled);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/searchUserByName")
	public ResponseDTO<List<SearchUserByNameResponse>> searchUserByName(@RequestBody SearchUserByNameRequest searchUserByNameRequest ,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside searchUserByName method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<List<SearchUserByNameResponse>> responseDTO = new ResponseDTO<List<SearchUserByNameResponse>>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.searchUserByName(searchUserByNameRequest,userDTO));
					
				
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	@PostMapping("/updateUserProfileCompletionStatus")
	public ResponseDTO<String> updateUserProfileCompletionStatus(UpdateUserProfileCompletionStatusRequest updateUserProfileCompletionStatusRequest,HttpServletResponse httpServletResponse) {

		logger.info("CaseSetController - Inside updateUserProfileCompletionStatus method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				
				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(userService.updateUserProfileCompletionStatus(updateUserProfileCompletionStatusRequest,userDTO));
					
				
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
 }
	
	
	 @PostMapping("/CommunityLineListExcelGeneration")
		public ResponseDTO<CommunityExcelGenerationResponse> communityExcelGeneration(@RequestBody CommunityExcelGenerationRequest communityExcelGenerationRequest,HttpServletRequest request,
				HttpServletResponse httpServletResponse) throws Exception{

			logger.info("User Controller - Inside communityExcelGeneration method");

		    ResponseDTO<CommunityExcelGenerationResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(userService.communityExcelGeneration(communityExcelGenerationRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.REPORT_GENERATION_SUCCESS);
				httpStatusCode = HttpStatus.OK.value();
	 
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
			/*UserDTO userDTO = new UserDTO(); 
			CommunityExcelGenerationResponse communityExcelGenerationResponse = userService.communityExcelGeneration(communityExcelGenerationRequest, userDTO);
			String fileName = communityExcelGenerationResponse.getPath();
			return downloadInputStreamResource.downloadFile(fileName, FilenameUtils.getExtension(fileName));*/
		}

		@PostMapping("/CommunityLineListAndReportLineListExcelGeneration")
		public ResponseDTO<CommunityExcelGenerationResponse> CommunityLineListAndReportLineListExcelGeneration(
				@RequestBody CommunityExcelGenerationRequest communityExcelGenerationRequest,
				HttpServletRequest request, HttpServletResponse httpServletResponse) throws Exception {

			logger.info("User Controller - Inside communityExcelGeneration method");

			ResponseDTO<CommunityExcelGenerationResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath = request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(userService.CommunityLineListAndReportLineListExcelGeneration(communityExcelGenerationRequest, userDTO));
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
	 	 
	 
	 @PostMapping("/setUserAppVersion")
		public ResponseDTO<String> setUserAppVersion(@RequestBody SetUserAppVersionRequest setUserAppVersionRequest ,HttpServletRequest request,
				HttpServletResponse httpServletResponse) {

			logger.info("RasabotController - Inside setUserAppVersion method");

			ResponseDTO<String> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(userService.setUserAppVersion(setUserAppVersionRequest, userDTO));
				httpStatusCode = HttpStatus.OK.value();
	 
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 
	 @PostMapping("/getUserAppVersion")
		public ResponseDTO<String> getUserAppVersion(@RequestBody GetUserAppVersionRequest getUserAppVersionRequest,HttpServletRequest request,
				HttpServletResponse httpServletResponse) {

			logger.info("RasabotController - Inside getUserAppVersion method");

			ResponseDTO<String> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(userService.getUserAppVersion(getUserAppVersionRequest, userDTO));
				httpStatusCode = HttpStatus.OK.value();
	 
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 
	 
	 @PostMapping("/getUserListByHealthWorkerId")
		public ResponseDTO<GetUserListByHealthWorkerIdResponse> getUserListByHealthWorkerId(@RequestBody GetUserListByHealthWorkerIdRequest getUserListByHealthWorkerIdRequest ,HttpServletResponse httpServletResponse) {

			logger.info("User Controller - Inside getUserListByHealthWorkerId method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<GetUserListByHealthWorkerIdResponse> responseDTO = new ResponseDTO<GetUserListByHealthWorkerIdResponse>();

					
					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						responseDTO.setData(userService.getUserListByHealthWorkerId(getUserListByHealthWorkerIdRequest,userDTO));
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
	 }
	 
	 
	 @PostMapping("/getUserRegistrationInfoByUserId")
		public ResponseDTO<GetUserRegistrationInfoByUserIdResponse> getUserRegistrationInfoByUserId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetUserRegistrationInfoByUserIdRequest getUserRegistrationInfoByUserIdRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUserRegistrationInfoByUserId method");

			ResponseDTO<GetUserRegistrationInfoByUserIdResponse> responseDTO = new ResponseDTO<GetUserRegistrationInfoByUserIdResponse>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.getUserRegistrationInfoByUserId(getUserRegistrationInfoByUserIdRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 
	 	
	 @PostMapping("/removeOldUsersChatData")
		public ResponseDTO<String> removeOldUsersChatData( //@RequestHeader(value = "accessToken") String accessToken,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUserRegistrationInfoByUserId method");

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.removeOldUsersChatData(userDTO));
				responseDTO.setMessage(AppMessages.MSG_REMOVE_OLD_USERS_CHAT_DATA);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 @PostMapping("/addUserForLiveChat")
		public ResponseDTO<String> addUserForLiveChat(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody AddUserForLiveChatRequest addUserForLiveChatRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside addApplicant method");

			ResponseDTO<String> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.addUserForLiveChat(addUserForLiveChatRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 
	 @PostMapping("/getUserForLiveChatList")
	    public ResponseDTO<UserForLiveChat> getUserForLiveChatList(@RequestBody GetUserForLiveChatListRequest getUserForLiveChatListRequest,
	                                                                          HttpServletResponse httpServletResponse) {

	        logger.info("UserController - Inside UserForLiveChatList method");

	        ResponseDTO<UserForLiveChat> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(userService.getUserForLiveChatList(getUserForLiveChatListRequest, userDTO));
	            responseDTO.setMessage(AppMessages.MSG_GET_QUESTIONS_BY_SERVICE_ID);
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	 
	 
	 @PostMapping("/externalUserLogin")
		public ResponseDTO<AddApplicantResponse> exteralUserLogin(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody  ApplicantIfExistRequest applicantIfExists,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside checkIfExistsApplicant method");
			
			ResponseDTO<AddApplicantResponse> responseDTO = new ResponseDTO<AddApplicantResponse>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.exteralUserLogin(applicantIfExists, userDTO));
				responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
				
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
			return responseDTO;
		}
	 
	 @PostMapping("/getUsersByCommunityIdWithRegistrationFilter")
		public ResponseDTO<List<GetUsersByCommunityIdResponse>> getUsersByCommunityIdWithRegistrationFilter( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetUsersByCommunityIdWithRegistrationFilterRequest getUsersByCommunityIdWithRegistrationFilterRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getApplicantByCommunityId method");

			ResponseDTO<List<GetUsersByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetUsersByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.getUsersByCommunityIdWithRegistrationFilter(getUsersByCommunityIdWithRegistrationFilterRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();
	      } else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}


	 @PostMapping("/updateUserRegistrationQuestionIds")
		public ResponseDTO<String> updateUserRegistrationQuestionIds( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid UpdateUserRegistrationQuestionIdsRequest updateUserRegistrationQuestionIdsRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getApplicantByCommunityId method");

			ResponseDTO<String> responseDTO = new ResponseDTO<>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.updateUserRegistrationQuestionIds(updateUserRegistrationQuestionIdsRequest, userDTO));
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
	 
	 
	 @PostMapping("/getApplicantByCommunityIdWithRegistrationFilter")
		public ResponseDTO<List<GetApplicantByCommunityIdResponse>> getApplicantByCommunityIdWithRegistrationFilter( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetApplicantByCommunityIdWithRegistrationFilterRequest getApplicantByCommunityIdWithRegistrationFilterRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getApplicantByCommunityId method");

			ResponseDTO<List<GetApplicantByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetApplicantByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.getApplicantByCommunityIdWithRegistrationFilter(getApplicantByCommunityIdWithRegistrationFilterRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}

	 @PostMapping("/updateIsActiveFlags")
		public ResponseDTO<String> updateIsActiveFlags( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid @NotNull UpdateIsActiveFlagsRequest updateIsActiveFlagsRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateIsASctiveFlags method");

			ResponseDTO<String> responseDTO = new ResponseDTO<>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.updateIsActiveFlags(updateIsActiveFlagsRequest, userDTO));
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
	 
	 
	 @PostMapping("/unblockUserForCommunity")
		public ResponseDTO<String> unblockUserForCommunity( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid @NotNull UnblockUserForCommunityRequest unblockUserForCommunityRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateIsASctiveFlags method");

			ResponseDTO<String> responseDTO = new ResponseDTO<>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.unblockUserForCommunity(unblockUserForCommunityRequest, userDTO));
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
	 
	 @PostMapping("/getUserStatus")
		public ResponseDTO<GetUserStatusResponse> getUserStatus( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid @NotNull GetUserStatusRequest getUserStatusRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateIsASctiveFlags method");

			ResponseDTO<GetUserStatusResponse> responseDTO = new ResponseDTO<>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.getUserStatus(getUserStatusRequest, userDTO));
				responseDTO.setMessage("Data Retrieved Successfully");
				httpStatusCode = HttpStatus.OK.value();
	      } else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	 
	 
	 @PostMapping("/getCohortCount")
	 public ResponseDTO< List<GetCohortCountResponse>> getCohortCount( 
			 @RequestBody @Valid @NotNull GetCohortCountRequest getCohortCountRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside getCohortCount method");

		 ResponseDTO< List<GetCohortCountResponse>> responseDTO = new ResponseDTO<>();
		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {

			 responseDTO.setData(userService.getCohortCount(getCohortCountRequest, userDTO));
			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }
	 @PostMapping("/getCohortCountUserWise")
	 public ResponseDTO< List<GetCohortCountUserWiseResponse>> getCohortCountUserWise( 
			 @RequestBody @Valid @NotNull GetCohortCountUserWiseRequest getCohortCountUserWiseRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside getCohortCount method");

		 ResponseDTO<List<GetCohortCountUserWiseResponse>> responseDTO = new ResponseDTO<>();
		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {

			 responseDTO.setData(userService.getCohortCountUserWise(getCohortCountUserWiseRequest, userDTO));
			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }
	 
	  
	 @PostMapping("/getUnaidsDashboarOverviewCounters")
	 public ResponseDTO<GetUnaidsDashboarOverviewCounterseResponse> getUnaidsDashboarOverviewCounters( 
			 @RequestBody @Valid @NotNull GetUnaidsDashboarOverviewCounterseRequest getUnaidsDashboarOverviewCountersRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside getUnaidsDashboarOverviewCounters method");

		 ResponseDTO<GetUnaidsDashboarOverviewCounterseResponse> responseDTO = new ResponseDTO<>();
		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {

			 responseDTO.setData(userService.getUnaidsDashboarOverviewCounters(getUnaidsDashboarOverviewCountersRequest, userDTO));
			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }
	 

	 @PostMapping("/getLastActive30Days")
	 public ResponseDTO<Integer> getLastActive30Days( 
			 @RequestBody @Valid @NotNull LastActive30DaysRequest getLastActive30DaysRequest,
			 HttpServletResponse httpServletResponse) {

		  logger.info("UserController - Inside getLastActive30Days method");

		 ResponseDTO<Integer> responseDTO = new ResponseDTO<>();
		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {

			 responseDTO.setData(userService.getLastActive30Days(getLastActive30DaysRequest, userDTO));
			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
     }

	 @PostMapping("/getHealthWorkerByCommunityId")
	 public ResponseDTO<List<User>> getHealthWorkerByCommunityId( 
			 @RequestBody @Valid @NotNull GetHealthWorkerByCommunityIdRequest getHealthWorkerByCommunityIdRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside getHealthWorkerByCommunityId method");

		 ResponseDTO<List<User>> responseDTO = new ResponseDTO<>();

		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {


			 responseDTO.setData(userService.getHealthWorkerByCommunityIdRequest(getHealthWorkerByCommunityIdRequest, userDTO));

			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }
	 
	 
	/* @PostMapping("/getUserCountCountWiseByCommunityId")
	 public ResponseDTO<GetUserCountCountWiseByCommunityIdResponse> getUserCountCountWiseByCommunityId( 
			 @RequestBody @Valid @NotNull GetUserCountCountWiseByCommunityIdRequest getUserCountCountWiseByCommunityIdRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside getUserCountCountWiseByCommunityId method");

		 ResponseDTO<GetUserCountCountWiseByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {


			 responseDTO.setData(userService.getUserCountCountWiseByCommunityId(getUserCountCountWiseByCommunityIdRequest, userDTO));

			 responseDTO.setMessage("Data Retrieved Successfully");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }*/
	 
	 @PostMapping("/approveUser")
	 public ResponseDTO<String> approveUser( 
			 @RequestBody @Valid @NotNull ApproveUserRequest approveUserRequest,
			 HttpServletResponse httpServletResponse) {

		 logger.info("UserController - Inside approveUser method");

		 ResponseDTO<String> responseDTO = new ResponseDTO<>();

		 int httpStatusCode;

		 //TODO: Need to uncomment once Token is Generated
		 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		 if(Objects.nonNull(userDTO)) {
			 responseDTO.setData(userService.approveUser(approveUserRequest, userDTO));
			 responseDTO.setMessage("User Approved");
			 httpStatusCode = HttpStatus.OK.value();
		 } else {
			 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		 }

		 httpServletResponse.setStatus(httpStatusCode);
		 responseDTO.setStatus(httpStatusCode);

		 return responseDTO;
	 }
	 
	 
		@PostMapping("/updateNotificationIndicators")
		public ResponseDTO<String> updateNotificationIndicators(
				@RequestBody @Valid @NotNull GetUserProfileRequest updateNotificationIndicators,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateNotificationIndicators method");

			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;

			// TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.updateNotificationIndicators(updateNotificationIndicators, userDTO));

				responseDTO.setMessage("Data Retrieved Successfully");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/declineUser")
		 public ResponseDTO<String> declineUser( 
				 @RequestBody @Valid @NotNull DeclineUserRequest declineUserRequest,
				 HttpServletResponse httpServletResponse) {

			 logger.info("UserController - Inside declineUser method");

			 ResponseDTO<String> responseDTO = new ResponseDTO<>();

			 int httpStatusCode;

			 //TODO: Need to uncomment once Token is Generated
			 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			 if(Objects.nonNull(userDTO)) {
				 responseDTO.setData(userService.declineUser(declineUserRequest, userDTO));
				 responseDTO.setMessage("User Declined");
				 httpStatusCode = HttpStatus.OK.value();
			 } else {
				 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			 }

			 httpServletResponse.setStatus(httpStatusCode);
			 responseDTO.setStatus(httpStatusCode);

			 return responseDTO;
		 }
		@PostMapping("/userApprovalStatus")
		 public ResponseDTO<String> userApprovalStatus( 
				 @RequestBody @Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest,
				 HttpServletResponse httpServletResponse) {

			 logger.info("UserController - Inside userApprovalStatus method");

			 ResponseDTO<String> responseDTO = new ResponseDTO<>();

			 int httpStatusCode;

			 //TODO: Need to uncomment once Token is Generated
			 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			 if(Objects.nonNull(userDTO)) {
				 responseDTO.setData(userService.userApprovalStatus(userApprovalStatusRequest, userDTO));
				 responseDTO.setMessage("User Approval Status");
				 httpStatusCode = HttpStatus.OK.value();
			 } else {
				 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			 }

			 httpServletResponse.setStatus(httpStatusCode);
			 responseDTO.setStatus(httpStatusCode);

			 return responseDTO;
		 }

		@PostMapping("/userNameCheck")
		 public ResponseDTO<String> userNameCheck( 
				 @RequestBody @Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest,
				 HttpServletResponse httpServletResponse) {

			 logger.info("UserController - Inside userApprovalStatus method");

			 ResponseDTO<String> responseDTO = new ResponseDTO<>();

			 int httpStatusCode;

			 //TODO: Need to uncomment once Token is Generated
			 UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			 if(Objects.nonNull(userDTO)) {
				 responseDTO.setData(userService.userNameCheck(userApprovalStatusRequest, userDTO));
				 responseDTO.setMessage("UserName Check");
				 httpStatusCode = HttpStatus.OK.value();
			 } else {
				 httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				 responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			 }

			 httpServletResponse.setStatus(httpStatusCode);
			 responseDTO.setStatus(httpStatusCode);

			 return responseDTO;
		 }
		
		@PostMapping("/getUniqueUserDataChannelWise")
		public ResponseDTO<GetUniqueUserDataChannelWiseResponse> getUniqueUserDataChannelWise(@RequestBody GetUniqueUserDataChannelWiseRequest getUniqueUserDataChannelWiseRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUniqueUserDataChannelWise method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<GetUniqueUserDataChannelWiseResponse> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getUniqueUserDataChannelWise(getUniqueUserDataChannelWiseRequest,userDTO));
				responseDTO.setMessage("User Data Retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/dataAggregationForUser")
		public ResponseDTO<String> dataAggregationForUser(@RequestBody DataAggregationForUserRequest dataAggregationForUserRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside dataAggregationForUser method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.dataAggregationForUser(dataAggregationForUserRequest,userDTO));
				responseDTO.setMessage("User Data Retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/addUpdateUserIndicatorQuestionMapping")
		public ResponseDTO<String> addUpdateUserIndicatorQuestionMapping(@RequestBody AddUpdateUserIndicatorQuestionMappingRequest addUpdateUserIndicatorQuestionMappingRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside addUpdateUserIndicatorQuestionMapping method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.addUpdateUserIndicatorQuestionMapping(addUpdateUserIndicatorQuestionMappingRequest,userDTO));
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
		
		@PostMapping("/getUserIndicatorQuestionMapping")
		public ResponseDTO<GetUserIndicatorQuestionMappingResponse> getUserIndicatorQuestionMapping(@RequestBody GetUserIndicatorQuestionMappingRequest getUserIndicatorQuestionMappingRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUserIndicatorQuestionMapping method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<GetUserIndicatorQuestionMappingResponse> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getUserIndicatorQuestionMapping(getUserIndicatorQuestionMappingRequest,userDTO));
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
		

		@PostMapping("/updateUserStatusCIHR")
		public ResponseDTO<UpdateUserStatusCIHRResponse> updateUserStatusCIHR(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody  UpdateUserStatusCIHRRequest updateUserStatusCIHRRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateUserStatusCIHR method");

			ResponseDTO<UpdateUserStatusCIHRResponse> responseDTO = new ResponseDTO<UpdateUserStatusCIHRResponse>();
			int httpStatusCode;

			
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.updateUserStatusCIHR(updateUserStatusCIHRRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_PROFILE_UPDATE);
				
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		
		@PostMapping("/getCihrUserDataTable")
		public ResponseDTO<GetCihrUserDataTableResponse> getCihrUserDataTable(@RequestBody GetCihrUserDataTableRequest getCihrUserDataTableRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getCihrUserDataTable method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<GetCihrUserDataTableResponse> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getCihrUserDataTable(getCihrUserDataTableRequest,userDTO));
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
		
		@PostMapping("/getCihrUserTrendChart")
		public ResponseDTO<GetCihrUserTrendChartResponse> getCihrUserTrendChart(@RequestBody GetCihrUserTrendChartRequest getCihrUserTrendChartRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getCihrUserTrendChart method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<GetCihrUserTrendChartResponse> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getCihrUserTrendChart(getCihrUserTrendChartRequest,userDTO));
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
		
		@PostMapping("/getReportedUserList")
		public ResponseDTO<List<GetReportedUserListResponse>> getReportedUserList(@RequestBody GetReportedUserListRequest getReportedUserListtRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getReportedUserList method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<List<GetReportedUserListResponse>> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getReportedUserList(getReportedUserListtRequest,userDTO));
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
		
		@PostMapping("/changeUserRegistrationMapping")
		public ResponseDTO<String> changeUserRegistrationMapping(@RequestBody ChangeUserRegistrationMappingRequest changeUserRegistrationMappingRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside changeUserRegistrationMapping method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.changeUserRegistrationMapping(changeUserRegistrationMappingRequest,userDTO));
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
		
		@PostMapping("getMonthWiseUsersCount")
		ResponseDTO<Map<String, Integer>> getMonthWiseUsersCount(@RequestBody GetMonthWiseUsersCountRequest getMonthWiseUsersCount,HttpServletResponse httpServletResponse)
		{
			logger.info("UserController - Inside getMonthWiseUsersCount method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<Map<String, Integer>> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getMonthWiseUsersCount(getMonthWiseUsersCount));
				responseDTO.setMessage("Data retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("getTrendChartSummary")
		ResponseDTO<GetTrendChartSummaryResponse> getTrendChartSummary(@RequestBody GetTrendSummaryChartRequest getTrendSummaryChartRequest,HttpServletResponse httpServletResponse)
		{
			logger.info("UserController - Inside getTrendChartSummary method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();
			
			ResponseDTO<GetTrendChartSummaryResponse> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getTrendChartSummary(getTrendSummaryChartRequest));
				responseDTO.setMessage("Data retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		@PostMapping("saveUserCheckin")
		public ResponseDTO<String> checkinUser(@RequestBody UserCheckInRequest checkinRequest,HttpServletResponse httpServletResponse) {
			ResponseDTO<String> responseDTO = new ResponseDTO<>();
			int httpStatusCode;
		    try {
		    	
		        responseDTO.setData(userActivityService.checkinUser(checkinRequest));
				responseDTO.setMessage("User checked in successfully.");
				httpStatusCode = HttpStatus.OK.value();
		        
		    } catch (Exception e) {
		    	responseDTO.setMessage("Error while checking in user: " + e.getMessage());
		    	httpStatusCode = HttpStatus.BAD_REQUEST.value();
//		        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while checking in user: " + e.getMessage());
		    }
		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);
		    return responseDTO;
		}
		

		@PostMapping("saveUserCheckout")
		public ResponseDTO<String> checkoutUser(@RequestBody UserCheckoutRequest checkoutRequest,
				HttpServletResponse httpServletResponse) {
			ResponseDTO<String> responseDTO = new ResponseDTO<>();
			int httpStatusCode;
			try {
				responseDTO.setData(userActivityService.checkoutUser(checkoutRequest));
				responseDTO.setMessage("User checked Out successfully.");
				httpStatusCode = HttpStatus.OK.value();
			} catch (Exception e) {
				// return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error
				// while checking Out user: " + e.getMessage());
				responseDTO.setMessage("Error while checking Out user: " + e.getMessage());
				httpStatusCode = HttpStatus.BAD_REQUEST.value();
			}
			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
			return responseDTO;
		}
	    
		@PostMapping("getUserCheckinStatus")
		public ResponseDTO<Map<String, Object>> getUserCheckinStatus(
		        @RequestBody UserCheckInRequest request,
		        HttpServletResponse httpServletResponse) {
			
			ResponseDTO<Map<String, Object>> responseDTO = new ResponseDTO<>();

		    try {
		    	 Map<String, Object> isCheckedIn = userActivityService
		                .isUserCheckedInToday(request.getCommunityId(), request.getUserId());

		       

		        responseDTO.setData(isCheckedIn);
		        responseDTO.setMessage("User check-in status fetched successfully.");
		        responseDTO.setStatus(HttpStatus.OK.value());
		        httpServletResponse.setStatus(HttpStatus.OK.value());

		    } catch (Exception e) {
		        Map<String, Object> data = new HashMap<>();
		        data.put("hasCheckedIn", false);

		        responseDTO.setData(data);
		        responseDTO.setMessage("Error while fetching check-in status: " + e.getMessage());
		        responseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
		        httpServletResponse.setStatus(HttpStatus.BAD_REQUEST.value());
		    }

		    return responseDTO;
		}
		
		@PostMapping("getUserActivity")
		public ResponseEntity<List<GetUserActivityResponse>> getUserActivity(@RequestBody GetUserActivityRequest getUserActivityRequest,HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUserActivityDataByDateRange method");

			UserDTO userDTO = new UserDTO(); 

			ResponseDTO<List<GetUserActivityResponse>> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				List<GetUserActivityResponse> userActivityDataList = userActivityService
						.getUserActivity(getUserActivityRequest);
				responseDTO.setData(userActivityDataList);
				responseDTO.setMessage("Data retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			responseDTO.setStatus(httpStatusCode);

			return ResponseEntity.status(httpStatusCode).body(responseDTO.getData());
		}

		
		@PostMapping("userActivityExcelGeneration")
		public ResponseDTO<UserActivityExcelGenerationResponse> userActivityExcelGeneration(@RequestBody UserActivityExcelGenerationRequest userActivityExcelGenerationRequest,HttpServletRequest request,
				HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside userActivityExcelGeneration method");

			ResponseDTO<UserActivityExcelGenerationResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(userActivityService.userActivityExcelGeneration(userActivityExcelGenerationRequest, userDTO));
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
		
		@PostMapping("/addAssistedUsersFromPayload")
		public ResponseDTO<AssistedUsersFromPayloadResponse> addAssistedUsersFromPayload(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody AddOfflineAssistedUsersRequest addOfflineAssistedUsersRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside addApplicant method");

			ResponseDTO<AssistedUsersFromPayloadResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.addAssistedUsersFromPayload(addOfflineAssistedUsersRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_ADD_APPLICANT);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/selectluckydrawuser")
		public ResponseDTO<LuckyDrawResponse> selectLuckyDrawUser(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody LuckyDrawRequest luckyDrawRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside selectLuckyDrawUser method");

			ResponseDTO<LuckyDrawResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.selectLuckyDrawUser(luckyDrawRequest));
				responseDTO.setMessage(AppMessages.MSG_GET_LUCKYDRAWUSER);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}

		@PostMapping("/updateGlobalForumUser")
		public ResponseDTO<String> updateGLobalForumUser(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody UpdateGLobalForumUserRequest updateGLobalForumUserRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside updateGLobalForumUser method");

			ResponseDTO<String> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.updateGlobalForumUser(updateGLobalForumUserRequest, userDTO));
				responseDTO.setMessage("Global Forum User Updated");
				httpStatusCode = HttpStatus.OK.value();
	  } else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;

	  }
		
		@PostMapping("/getUserIdReferredData")
		public ResponseDTO<GetUserIdReferredDataResponse> getUserIdReferredData(//@RequestHeader(value = "accessToken") String accessToken,
											 @RequestBody GetUserIdReferredDataRequest getUserIdReferredDataRequest,
											 HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getUserIdReferredData method");

			ResponseDTO<GetUserIdReferredDataResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getUserIdReferredData(getUserIdReferredDataRequest, userDTO));
				responseDTO.setMessage("User Data Retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;

	  }
		@PostMapping("/getChildUserofIndexUser")
		public ResponseDTO<List<User>> getChildUserofIndexUser(@RequestBody CheckSurveyBasedOnRegistration userCheckForIndexUser,HttpServletResponse httpServletResponse){
			
			logger.info("UserController - Inside getChildUserofIndexUser method");

			ResponseDTO<List<User>> responseDTO = new ResponseDTO();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {
				responseDTO.setData(userService.getChildUserofIndexUser(userCheckForIndexUser, userDTO));
				responseDTO.setMessage("Users Data Retrieved");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);
			return responseDTO;
			
		}
		
		@PostMapping("/checkIfIndexUser")
		public ResponseDTO<JSONObject> checkIfIndexUser(@RequestBody CheckSurveyBasedOnRegistration userCheckForIndexUser, HttpServletResponse httpServletResponse) {
		    
		    logger.info("UserController - Inside checkIfIndexUser method");

		    ResponseDTO<JSONObject> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		        JSONObject response = userService.checkIfIndexUser(userCheckForIndexUser);
		        if (response != null) {
		            responseDTO.setData(response);
		            responseDTO.setMessage("Index User Data Retrieved");
		            httpStatusCode = HttpStatus.OK.value();
		        } else {
		            responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
		            httpStatusCode = HttpStatus.NOT_FOUND.value();
		        }
		    } catch (BadRequestException e) {
		        responseDTO.setMessage(e.getMessage());
		        httpStatusCode = HttpStatus.BAD_REQUEST.value();
		    } catch (Exception e) {
		        logger.error("Unexpected error occurred while checking index user", e);
		        responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER_ERROR);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);
		    return responseDTO;
		}

		@PostMapping("/validateIndexUser")
		public ResponseDTO<JSONObject> validateIndexUser(@RequestBody CheckSurveyBasedOnRegistration userCheckForIndexUser, HttpServletResponse httpServletResponse) {
		    
		    logger.info("UserController - Inside checkIfIndexUser method");

		    ResponseDTO<JSONObject> responseDTO = new ResponseDTO<>();
		    int httpStatusCode;

		    try {
		        JSONObject response = userService.validateIndexUser(userCheckForIndexUser);
		        if (response != null) {
		            responseDTO.setData(response);
		            responseDTO.setMessage("Index User Data Retrieved");
		            httpStatusCode = HttpStatus.OK.value();
		        } else {
		            responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
		            httpStatusCode = HttpStatus.NOT_FOUND.value();
		        }
		    } catch (BadRequestException e) {
		        responseDTO.setMessage(e.getMessage());
		        httpStatusCode = HttpStatus.BAD_REQUEST.value();
		    } catch (Exception e) {
		        logger.error("Unexpected error occurred while checking index user", e);
		        responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER_ERROR);
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);
		    return responseDTO;
		}
		@PostMapping("/getRegAdminByCommunityId")
		public ResponseDTO<List<GetRegAdminByCommunityIdResponse>> getRegAdminByCommunityId( //@RequestHeader(value = "accessToken") String accessToken,
																							   @RequestBody @Valid GetRegAdminByCommunityRequest getRegAdminByCommunityRequest,
																							   HttpServletResponse httpServletResponse) {

			logger.info("UserController - Inside getApplicantByCommunityId method");

			ResponseDTO<List<GetRegAdminByCommunityIdResponse>> responseDTO = new ResponseDTO<List<GetRegAdminByCommunityIdResponse>>();
			int httpStatusCode;

			//TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

			if(Objects.nonNull(userDTO)) {

				responseDTO.setData(userService.getRegAdminByCommunityId(getRegAdminByCommunityRequest,responseDTO));
				//responseDTO.setDataSize(userService.getCountRegAdminByCommunityId(getRegAdminByCommunityRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_USER_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}

		@PutMapping("/updateQuestionresponses")
	    public ResponseDTO<String> updateQuestionresponses(
	            @RequestBody UpdateQuestionResponsesRequest request,
	            HttpServletResponse httpServletResponse) {

	        logger.info("RegistrationController - Inside updateResponses method");

	        ResponseDTO<String> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        String message = userService.updateQuestionResponses(request);

	        if (message != null) {
	            responseDTO.setData(message);
	            responseDTO.setMessage("Responses updated successfully.");
	            httpStatusCode = HttpStatus.OK.value();
	        } else {
	            responseDTO.setMessage("Failed to update responses.");
	            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
		
		@PostMapping("/resetAllDailyFlags")
		    public ResponseEntity<String> resetAllDailyFlags(@RequestParam(required = false) String communityId) {
		        try {
		            String message = userService.resetAllDailyFlags(communityId);
		            return ResponseEntity.ok(message);
		        } catch (Exception e) {
		            return ResponseEntity.status(500).body("An error occurred: " + e.getMessage());
		        }
		    }

			@PostMapping("/updateUserRoleBasedonRegistration")
			public ResponseDTO<JSONObject> updateUserRoleBasedonRegistration(
					@RequestBody CheckSurveyBasedOnRegistration userCheck, HttpServletResponse httpServletResponse) {

				logger.info("UserController - Inside updateUserRoleBasedonRegistration method");

				ResponseDTO<JSONObject> responseDTO = new ResponseDTO<>();
				int httpStatusCode;

				try {
					JSONObject response = userService.updateUserRoleBasedonRegistration(userCheck);
					if (response != null) {
						responseDTO.setData(response);
						responseDTO.setMessage("Updated Role Id");
						httpStatusCode = HttpStatus.OK.value();
					} else {
						responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
						httpStatusCode = HttpStatus.NOT_FOUND.value();
					}
				} catch (BadRequestException e) {
					responseDTO.setMessage(e.getMessage());
					httpStatusCode = HttpStatus.BAD_REQUEST.value();
				} catch (Exception e) {
					logger.error("Unexpected error occurred while checking index user", e);
					responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER_ERROR);
					httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
				return responseDTO;
			}
			
		    @PostMapping(value="/bulk-upload", consumes = {"multipart/form-data"})             // 4. POST /api/users/bulk-upload
		    public ResponseEntity<BulkUserUploadResponse> bulkUpload(
		            @RequestParam MultipartFile file,        // 5. Get file from request
		            @RequestParam String communityId) {
		        
		        logger.info("Upload started for: {}", communityId);  // 6. Log info
		        BulkUserUploadResponse response = userService.processUserUpload(
		            file, communityId);                      // 8. Call service
		        
		        return ResponseEntity.ok(response);                   // 9. Return 200 OK
		    }
		
	

@PostMapping("/test/automaticCheckout")
public ResponseDTO<String> testAutomaticCheckout() {

    userActivityService.automaticCheckout();

    ResponseDTO<String> response = new ResponseDTO<>();
    response.setStatus(HttpStatus.OK.value());
    response.setMessage("Automatic checkout executed successfully.");

    return response;
}

} 
