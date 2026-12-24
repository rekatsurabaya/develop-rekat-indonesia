package com.dure.imonitor.community.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.response.ServiceExcelGenerationResponse;
import com.dure.imonitor.community.controller.request.AssistedModelLoginRequest;
import com.dure.imonitor.community.dto.AddServerConfigurationRequest;
import com.dure.imonitor.community.dto.CommunityBrandingDTO;
import com.dure.imonitor.community.dto.CommunityCategoryLinkingDTO;
import com.dure.imonitor.community.dto.CommunityConfigurationDTO;
import com.dure.imonitor.community.dto.CommunitySocialApiDTO;
import com.dure.imonitor.community.dto.CommunitySupportLinkingDTO;
import com.dure.imonitor.community.dto.CommunityTemplateLinkingDTO;
import com.dure.imonitor.community.dto.GeoLocation;
import com.dure.imonitor.community.dto.TranslationsDTO;
import com.dure.imonitor.community.model.AutomatedRemainder;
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
import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.VASConfigDetails;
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
import com.dure.imonitor.community.request.NotificationRequest;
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
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getconnected.request.GetIconByCommunityIdRequest;
import com.dure.imonitor.nearme.response.GetUserLocationByServiceQuestionIdResponse;
import com.dure.imonitor.social.request.GetCommunityListUsingTemplateRequest;
import com.dure.imonitor.social.response.GetCommunityListUsingTemplateResponse;
import com.dure.imonitor.social.service.ChatbotService;
import com.dure.imonitor.twilio.survey.models.IVRCallRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.response.OverviewResponse;
import com.dure.imonitor.user.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import net.sf.json.JSONObject;

/**
 * Community Controller to handle all community API's
 * 
 * @author iMonitor Development Team
 * @version 1.0
 *
 */
@RestController
@RequestMapping("/v1.0/community/")
@Tag(name = "communityController")
public class CommunityController {

	private static final Logger logger = LogManager.getLogger(CommunityController.class);

	@Autowired
	CommunityService communityService;

	@Autowired
	UserService userService;

	@Autowired
	ChatbotService chatbotService;
	
	@Autowired
	PDFAsyncServiceImpl pdfasyncServiceImpl;

	@Value("${twilio.sid}")
	String twilioSid;
	@Value("${twilio.pwd}")
	String twilioPwd;
	@Value("${twilio.phonenumber}")
	String twilioPhoneNumber;
	@Value("${twilio.whasappnumber}")
	String twilioWhatsappNumber;

	@PostMapping("/registerCommunity")
	public ResponseDTO<CommunityRegistrationResponse> registerCommunity(
			@RequestBody CommunityRegistrationRequest communityRegistrationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside registerCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityRegistrationResponse> responseDTO = new ResponseDTO<CommunityRegistrationResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.registerCommunity(communityRegistrationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_REGISTER_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterLangugageList")
	public ResponseDTO<List<GetMasterLanguageListResponse>> getMasterLangugageList(
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside masterLanguageList method");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		// TODO: Need to define logic for token generation

		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetMasterLanguageListResponse>> responseDTO = new ResponseDTO<List<GetMasterLanguageListResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getMasterLangugageList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_LANGUAGE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info(
				"CommunityController - Inside masterLanguageList method time taken  " + stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getTranslationsByCommunityId")
	public ResponseDTO<GetTranslationsByCommunityIdResponse> getTranslationsByCommunityId(
			@RequestBody GetTranslationsByCommunityIdRequest getTranslationsByCommunityId,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside getTranslationsByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetTranslationsByCommunityIdResponse> responseDTO = new ResponseDTO<GetTranslationsByCommunityIdResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getTranslationsByCommunityId(getTranslationsByCommunityId, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_LABEL_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside getTranslationsByCommunityId method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/addTranslationsByCommunityId")
	public ResponseDTO<TranslationsDTO> addTranslationsByCommunityId(@RequestBody TranslationsDTO translationsDTO,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addTranslationsByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<TranslationsDTO> responseDTO = new ResponseDTO<TranslationsDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addTranslationsByCommunityId(translationsDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_LABEL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityWiseLanguages")
	public ResponseDTO<List<CommunityLanguageLinking>> getCommunityWiseLanguages(
			@RequestBody GetCommunityWiseLanguagesRequest getCommunityWiseLanguageRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityWiseLanguages method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunityLanguageLinking>> responseDTO = new ResponseDTO<List<CommunityLanguageLinking>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getCommunityWiseLanguages(getCommunityWiseLanguageRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_LANGUAGE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PostMapping("/verifyEmailPassword")
	public ResponseDTO<VerifyEmailPasswordResponse> verifyEmailPassword(@RequestBody VerifyEmailPasswordRequest verifyEmailPasswordRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside dashboardLogin method");

		ResponseDTO<VerifyEmailPasswordResponse> responseDTO = new ResponseDTO<VerifyEmailPasswordResponse>();

		int httpStatusCode;

		if (Objects.nonNull(verifyEmailPasswordRequest)) {

			responseDTO.setData(communityService.verifyEmailPassword(verifyEmailPasswordRequest));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SUCCESSFUL_LOGIN);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside dashboardLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}
	
	
	@PostMapping("/dashboardLogin")
	public ResponseDTO<LoginResponse> dashboardLogin(@RequestBody LoginRequest loginRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside dashboardLogin method");

		ResponseDTO<LoginResponse> responseDTO = new ResponseDTO<LoginResponse>();

		int httpStatusCode;

		if (Objects.nonNull(loginRequest)) {

			responseDTO.setData(communityService.dashboardLogin(loginRequest));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SUCCESSFUL_LOGIN);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside dashboardLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}
	
	@PostMapping("/kioskLogin")
	public ResponseDTO<LoginResponse> kioskLogin(@RequestBody KioskLoginRequest kioskloginRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside kioskLogin method");

		ResponseDTO<LoginResponse> responseDTO = new ResponseDTO<LoginResponse>();

		int httpStatusCode;

		if (Objects.nonNull(kioskloginRequest)) {

			responseDTO.setData(communityService.kioskLogin(kioskloginRequest));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SUCCESSFUL_LOGIN);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside kioskLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}


	// development done by Rahul on 08102020

	@PostMapping("/getDashboardConfigurationByCommunityId")
	public ResponseDTO<GetDashboardConfigurationByCommunityIdResponse> getDashboardConfigurationByCommunityId( // @RequestHeader(value
																												// =
																												// "accessToken")
																												// String
																												// accessToken,
			@RequestBody @Valid GetDashboardConfigurationByCommunityIdRequest getDashboardConfigurationByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getDashboardConfigurationByCommunityId method");

		ResponseDTO<GetDashboardConfigurationByCommunityIdResponse> responseDTO = new ResponseDTO<GetDashboardConfigurationByCommunityIdResponse>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService
					.getDashboardConfigurationByCommunityId(getDashboardConfigurationByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_DASHBOARD_CONFIG_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateCommunity")
	public ResponseDTO<CommunityUpdateResponse> updateCommunity(
			@RequestBody CommunityUpdateRequest communityUpdateRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside updateCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityUpdateResponse> responseDTO = new ResponseDTO<CommunityUpdateResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.updateCommunity(communityUpdateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityDetails")
	public ResponseDTO<CommunityDetailsResponse> getCommunityDetails(
			@RequestBody CommunityDetailsRequest communityDetailsRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityDetails method");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityDetailsResponse> responseDTO = new ResponseDTO<CommunityDetailsResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getCommunityDetails(communityDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_REGISTER_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info(
				"CommunityController - Inside getCommunityDetails method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getAppVersion")
	public ResponseDTO<AppversionResponse> getAppVersion(@RequestBody CommunityDetailsRequest communityDetailsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getAppVersion method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<AppversionResponse> responseDTO = new ResponseDTO<AppversionResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getAppVersion(communityDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CONFIGURATION_STATUS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/publishCommunity")
	public ResponseDTO<CommunitySocialApiDTO> publishCommunity(
			@RequestBody PublishCommunityRequest publishCommunityRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside publishCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunitySocialApiDTO> responseDTO = new ResponseDTO<CommunitySocialApiDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.publishCommunity(publishCommunityRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_PUBLISH_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getTranslationsByCommunityIdForRegisteredLanguages")
	public ResponseDTO<GetTranslationsByCommunityIdForRegisteredLanguagesResponse> getTranslationsByCommunityIdForRegisteredLanguages(
			@RequestBody GetTranslationsByCommunityIdForRegisteredLanguagesRequest getTranslationsByCommunityIdForRegisteredLanguagesRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getTranslationsByCommunityIdForRegisteredLanguages method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetTranslationsByCommunityIdForRegisteredLanguagesResponse> responseDTO = new ResponseDTO<GetTranslationsByCommunityIdForRegisteredLanguagesResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getTranslationsByCommunityIdForRegisteredLanguages(
					getTranslationsByCommunityIdForRegisteredLanguagesRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_LABEL_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteLabelFromTranslationsByCommunityId")
	public ResponseDTO<TranslationsDTO> deleteLabelFromTranslationsByCommunityId(
			@RequestBody TranslationsDTO translationsDTO, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside deleteLabelFromTranslationsByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<TranslationsDTO> responseDTO = new ResponseDTO<TranslationsDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.deleteLabelFromTranslationsByCommunityId(translationsDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_LABEL);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addProgramData")
	public ResponseDTO<String> addProgramData(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddProgramDataRequest addProgramDataRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addProgramData method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.addProgramData(addProgramDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.ADD_PROGRAM);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateProgramData")
	public ResponseDTO<String> updateProgramData(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid UpdateProgramDataRequest updateProgramDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside updateProgramData method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.updateProgramData(updateProgramDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.UPDATE_PROGRAM);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getProgramDataById")
	public ResponseDTO<List<GetProgramDataByIdResponse>> getProgramDataById( // @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody @Valid GetProgramDataByIdRequest getProgramDataByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getProgramDataById method");

		ResponseDTO<List<GetProgramDataByIdResponse>> responseDTO = new ResponseDTO<List<GetProgramDataByIdResponse>>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getProgramDataById(getProgramDataByIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_PROGRAM);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityBrandingByCommunityId")
	public ResponseDTO<CommunityBrandingDTO> getCommunityBrandingByCommunityId(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody CommunityBrandingRequest communityBrandingRequest, HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside getCommunityBrandingByCommunityId method");

		ResponseDTO<CommunityBrandingDTO> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getCommunityBrandingByCommunityId(communityBrandingRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.COMMUNITY_BRANDING_DETAIILS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside getCommunityBrandingByCommunityId method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getTemplatesByCommunityId")
	public ResponseDTO<CommunityTemplateLinkingDTO> getTemplatesByCommunityId(
			@RequestBody GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside getTemplatesByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityTemplateLinkingDTO> responseDTO = new ResponseDTO<CommunityTemplateLinkingDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getTemplatesByCommunityId(getTemplatesByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMMUNITY_TEMPLATE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside getTemplatesByCommunityId method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/cloneCommunityData")
	public ResponseDTO<String> cloneCommunityData(@RequestBody CloneCommunityDataRequest cloneCommunityDataRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloneCommunityData method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.cloneCommunityData(cloneCommunityDataRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/communityListForCloning")
	public ResponseDTO<List<CommunityListResponse>> communityListForCloning(
			@RequestBody CommunityListForCloningRequest communityListForCloningRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside communityListForCloning method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunityListResponse>> responseDTO = new ResponseDTO<List<CommunityListResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.communityListForCloning(communityListForCloningRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/CloningDataListByCommunityId")
	public ResponseDTO<CloningDataListByCommunityIdResponse> cloningDataListByCommunityId(
			@RequestBody CloningDataListByCommunityIdRequest cloningDataListByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside cloningDataListByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CloningDataListByCommunityIdResponse> responseDTO = new ResponseDTO<CloningDataListByCommunityIdResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					communityService.cloningDataListByCommunityId(cloningDataListByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateCommunityBranding")
	public ResponseDTO<String> updateCommunityBranding(
			@RequestBody CommunityBrandingUpdateRequest communityBrandingUpdateRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside updateCommunityBranding method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.updateCommunityBranding(communityBrandingUpdateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityListUsingTemplate")
	public ResponseDTO<GetCommunityListUsingTemplateResponse> getCommunityListUsingTemplate(
			@RequestBody @Valid GetCommunityListUsingTemplateRequest getCommunityListUsingTemplateRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityListUsingTemplate method");

		ResponseDTO<GetCommunityListUsingTemplateResponse> responseDTO = new ResponseDTO<GetCommunityListUsingTemplateResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					chatbotService.getCommunityListUsingTemplate(getCommunityListUsingTemplateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMMUNITY_TEMPLATE_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getChannelListByCommunityId")
	public ResponseDTO<GetChannelListByCommunityIdResponse> getChannelListByCommunityId(
			@RequestBody GetChannelListByCommunityIdRequest getChannelListByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getChannelListByCommunityId method");

		ResponseDTO<GetChannelListByCommunityIdResponse> responseDTO = new ResponseDTO<GetChannelListByCommunityIdResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(communityService.getChannelListByCommunityId(getChannelListByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CHANNEL_LIST_BY_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addChannelsForCommunityId")
	public ResponseDTO<String> addChannelsForCommunityId(
			@RequestBody AddChannelsForCommunityIdRequest addChannelsForCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addChannelsForCommunityId method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.addChannelsForCommunityId(addChannelsForCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CHANNEL_ADDITION_FOR_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/defineViewTypeForContentList")
	public ResponseDTO<String> defineViewTypeForContentList(
			@RequestBody DefineViewTypeForContentListRequest defineViewTypeForContentListRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside defineViewTypeForContentList method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					communityService.defineViewTypeForContentList(defineViewTypeForContentListRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_DEFINE_VIEWTYPE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/saveCommunityChannelConfiguration")
	public ResponseDTO<String> saveCommunityChannelConfiguration(
			@RequestBody SaveCommunityChannelConfigurationRequest saveCommunityChannelConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveCommunityChannelConfiguration method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService
					.saveCommunityChannelConfiguration(saveCommunityChannelConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CHANNEL_CONFIGURATION_FOR_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityChannelConfiguration")
	public ResponseDTO<GetCommunityChannelConfigurationResponse> getCommunityChannelConfiguration(
			@RequestBody GetCommunityChannelConfigurationRequest getCommunityChannelConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityChannelConfiguration method");

		ResponseDTO<GetCommunityChannelConfigurationResponse> responseDTO = new ResponseDTO<GetCommunityChannelConfigurationResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService
					.getCommunityChannelConfiguration(getCommunityChannelConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CHANNEL_CONFIGURATION_BY_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/saveCommunityPaymentGatewayConfiguration")
	public ResponseDTO<String> saveCommunityPaymentGatewayConfiguration(
			@RequestBody SaveCommunityPaymentGatewayConfigurationRequest saveCommunityPaymentGatewayConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveCommunityPaymentGatewayConfiguration method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.saveCommunityPaymentGatewayConfiguration(
					saveCommunityPaymentGatewayConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_PAYMENT_GATEWAY_CONFIGURATION_FOR_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityList")
	public ResponseDTO<List<GetCommunityListResponse>> getCommunityList(HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityList method");

		ResponseDTO<List<GetCommunityListResponse>> responseDTO = new ResponseDTO<List<GetCommunityListResponse>>();

		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getCommunityList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMMUNITY_LIST);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityPaymentGatewayConfiguration")
	public ResponseDTO<GetCommunityPaymentGatewayConfigurationResponse> getCommunityPaymentGatewayConfiguration(
			@RequestBody GetCommunityPaymentGatewayConfigurationRequest getCommunityPaymentGatewayConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityPaymentGatewayConfiguration method");

		ResponseDTO<GetCommunityPaymentGatewayConfigurationResponse> responseDTO = new ResponseDTO<GetCommunityPaymentGatewayConfigurationResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService
					.getCommunityPaymentGatewayConfiguration(getCommunityPaymentGatewayConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CHANNEL_CONFIGURATION_BY_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	/* Community channel notification */
	@PostMapping("/notification")
	public ResponseDTO<IVRCallRequestResponse> whatsAppNotification(HttpServletRequest request,
			HttpServletResponse response, @RequestBody NotificationRequest communityRequest) throws Exception {
		logger.info("CommunityController - Inside notification method");
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
		if (communityRequest.getChannelTypes().stream().anyMatch(e -> e.contains("WhatsApp"))) {
			CommunityChannelLinking channelLinking = communityService
					.getCommunityChannelLinking(communityRequest.getCommunityId());

			// Find whatsapp channel
			ChannelDetails channelDetail = channelLinking.getChannelDetails() != null ? channelLinking
					.getChannelDetails().stream()
					.filter(channel -> "WhatsApp".equalsIgnoreCase(channel.getChannelName())).findAny().orElse(null)
					: null;
			if (channelDetail != null) {
				List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
				VASConfigDetails vasConfigDetail = null;
				for (VASConfigDetails vas : vasConfigDetails) {
					if ("SMS".equalsIgnoreCase(vas.getServiceType())) {
						vasConfigDetail = new VASConfigDetails();
						vasConfigDetail.setSmsAccountSid(vas.getSmsAccountSid());
						vasConfigDetail.setSmsAuthToken(vas.getSmsAuthToken());
						vasConfigDetail.setSmsFromNumber("whatsapp:" + vas.getSmsFromNumber());
					}
				}

				if (vasConfigDetail == null) {
					vasConfigDetail = new VASConfigDetails();
					vasConfigDetail.setSmsAccountSid(twilioSid);
					vasConfigDetail.setSmsAuthToken(twilioPwd);
					vasConfigDetail.setSmsFromNumber(twilioWhatsappNumber);

				}

				if (vasConfigDetail.getSmsAccountSid() != null && vasConfigDetail.getSmsAuthToken() != null) {

					Twilio.init(vasConfigDetail.getSmsAccountSid(), vasConfigDetail.getSmsAuthToken());
					if (vasConfigDetail.getSmsFromNumber() != null) {
						List<User> users = userService.getUsersBycommunity(communityRequest.getCommunityId());

						for (User user : users)
							if (user.getProfile() != null && user.getProfile().getPhoneNumber() != null) {
								responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
								Message message = Message.creator(
										new com.twilio.type.PhoneNumber(
												"whatsapp:" + user.getProfile().getPhoneNumber()),
										new com.twilio.type.PhoneNumber(vasConfigDetail.getSmsFromNumber()),
										"Thank you for your trust in " + communityRequest.getMessageBody()
												+ ". We would like to inform you that a new information has been published on "
												+ communityRequest.getMessageBody())
										.create();
							}

					}
				}

			}
		}
		return responseDTO;
	}

	@PostMapping("/saveCommunityTemplateList")
	public ResponseDTO<String> saveCommunityTemplateList(
			@RequestBody SaveCommunityTemplateRequest saveCommunityTemplateRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveCommunityTemplateList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.saveCommunityTemplateList(saveCommunityTemplateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMMUNITY_TEMPLATE_SAVE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/saveCommunitySupportList")
	public ResponseDTO<String> saveCommunitySupportList(
			@RequestBody SaveCommunitySupportRequest saveCommunitySupportRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveCommunitySupportList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.saveCommunitySupportList(saveCommunitySupportRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.SAVE_COMMUNITY_SUPPORT);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/saveCommunityCategoryList")
	public ResponseDTO<String> saveCommunityCategoryList(
			@RequestBody SaveCommunityCategoryRequest saveCommunityCategoryRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveCommunityCategoryList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.saveCommunityCategoryList(saveCommunityCategoryRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.SAVE_COMMUNITY_CATEGORY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityCategoryList")
	public ResponseDTO<List<CommunityCategoryLinkingDTO>> getCommunityCategoryList(
			@RequestBody GetCommunityCategoryListRequest getCommunityCategoryListRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityCategoryList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunityCategoryLinkingDTO>> responseDTO = new ResponseDTO<List<CommunityCategoryLinkingDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityCategoryList(getCommunityCategoryListRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.GET_COMMUNITY_CATEGORY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunitySupportList")
	public ResponseDTO<List<CommunitySupportLinkingDTO>> getCommunitySupportList(
			@RequestBody GetCommunitySupportListRequest getCommunitySupportListRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunitySupportList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunitySupportLinkingDTO>> responseDTO = new ResponseDTO<List<CommunitySupportLinkingDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunitySupportList(getCommunitySupportListRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.GET_COMMUNITY_SUPPORT);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getCommunityAndBranding")
	public ResponseDTO<CommunityDetailsResponse> getCommunityAndBranding(
			@RequestBody CommunityDetailsRequest communityDetailsRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCommunityDetails method");
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityDetailsResponse> responseDTO = new ResponseDTO<CommunityDetailsResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getCommunityAndBrandingDetails(communityDetailsRequest, userDTO));

			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_REGISTER_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info(
				"CommunityController - Inside getCommunityDetails method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getMasterAndTemplatesByCommunityId")
	public ResponseDTO<CommunityTemplateLinkingDTO> getMasterAndTemplatesByCommunityId(
			@RequestBody GetTemplatesByCommunityIdRequest getTemplatesByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside getTemplatesByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityTemplateLinkingDTO> responseDTO = new ResponseDTO<CommunityTemplateLinkingDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(
					communityService.getMasterAndTemplatesByCommunityId(getTemplatesByCommunityIdRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_COMMUNITY_TEMPLATE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside getTemplatesByCommunityId method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/saveDefaultAddessFromLatLong")
	public ResponseDTO<CommunityTemplateLinkingDTO> saveDefaultAddessFromLatLong(@RequestBody GeoLocation location,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside saveDefaultAddessFromLatLong method");

		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityTemplateLinkingDTO> responseDTO = new ResponseDTO<CommunityTemplateLinkingDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO) && location.getLatitude() != null && location.getLongitude() != null
				&& location.getCommunityId() != null) {
			communityService.saveDefaultLocation(location);
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PostMapping("/getOverviewContent")
	public ResponseDTO<OverviewResponse> getOverviewContent(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetUserCountForDashboardRequest getUserCountForDashboardRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserCountForDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<OverviewResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getOverviewResponse(getUserCountForDashboardRequest, userDTO));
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
	
	@PostMapping("/getCommunityLatLong")
	public ResponseDTO<CommunityLatLongResponse> getCommunityLatLong(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody CommunityLatLongRequest communityLatLongRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getCommunityDefaultLatLong method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityLatLongResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityLatLong(communityLatLongRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.GET_COMMUNITY_LATLONG);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/addConfiguration")
	public ResponseDTO<String> addConfiguration(@RequestBody AddConfigurationRequest addConfigurationRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addConfiguration(addConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_ADD_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getConfiguration")
	public ResponseDTO<CommunityConfigurationDTO> getConfiguration(@RequestBody GetConfigurationRequest getConfigurationRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityConfigurationDTO> responseDTO = new ResponseDTO<CommunityConfigurationDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getConfiguration(getConfigurationRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	
	@PostMapping("/addCommunitySectionLinking")
	public ResponseDTO<String> addCommunitySectionLinking(@RequestBody AddCommunitySectionLinkingRequest addCommunitySectionLinkingRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addCommunitySectionLinking method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addCommunitySectionLinking(addCommunitySectionLinkingRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_ADD_COMMUNITY_SECTION_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	
	@PostMapping("/updateCommunitySectionLinking")
	public ResponseDTO<String> updateCommunitySectionLinking(@RequestBody UpdateCommunitySectionLinkingRequest updateCommunitySectionLinkingRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside updateCommunitySectionLinking method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateCommunitySectionLinking(updateCommunitySectionLinkingRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_COMMUNITY_SECTION_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	
	@PostMapping("/getCommunitySectionLinking")
	public ResponseDTO<List<CommunitySectionLinking>> getCommunitySectionLinking(@RequestBody GetCommunitySectionLinkingRequest getCommunitySectionLinkingRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunitySectionLinking method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunitySectionLinking>> responseDTO = new ResponseDTO<List<CommunitySectionLinking>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunitySectionLinking(getCommunitySectionLinkingRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_SECTION_LINKING);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	@PostMapping("/getAllCommunities")
	public ResponseDTO<List<CommunityListResponse>> getAllCommunities(
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getAllCommunities method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunityListResponse>> responseDTO = new ResponseDTO<List<CommunityListResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getAllCommunities( userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getAllActiveCommunities")
	public ResponseDTO<List<CommunityListResponse>> getAllActiveCommunities(
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getAllCommunities method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<CommunityListResponse>> responseDTO = new ResponseDTO<List<CommunityListResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getAllActiveCommunities( userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_CLONE_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/publishCommunityTemplate")
	public ResponseDTO<String> publishCommunityTemplate(@RequestBody CommunityTemplateRequest templateRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside updateCommunitySectionLinking method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateCommunityTemplate(templateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_COMMUNITY_SECTION_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/updateTemplateConfStatus")
	public ResponseDTO<String> updateTemplateConfStatus(@RequestBody CommunityTemplateRequest templateRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside updateCommunitySectionLinking method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateCommunityTemplateConfig(templateRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_COMMUNITY_SECTION_CONFIGURATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/updateResponderNotifications")
	public ResponseDTO<String> updateResponderNotifications(@RequestBody UpdateResponderNotificationsRequest updateResponderNotificationsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside UpdateResponderNotifications method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateResponderNotifications(updateResponderNotificationsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_RESPONDER_NOTIFICATIONS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getResponderNotificationFlag")
	public ResponseDTO<Boolean> getResponderNotificationFlag(@RequestBody GetResponderNotificationFlagRequest getResponderNotificationFlagRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside GetResponderNotificationFlag method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<Boolean> responseDTO = new ResponseDTO<Boolean>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getResponderNotificationFlag(getResponderNotificationFlagRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_RESPONDER_NOTIFICATIONS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/broadcastNotificationsviaSocialMediaChannels")
	public ResponseDTO<String> broadcastNotificationsviaSocialMediaChannels(@RequestBody BroadcastNotificationsviaSocialMediaChannelsRequest broadcastNotificationsviaSocialMediaChannelsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside broacastNotificationsviaSocialMediaChannels method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.broadcastNotificationsviaSocialMediaChannels(broadcastNotificationsviaSocialMediaChannelsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_SEND_NOTIFICATION_VIA_SOCIAL_MEDIA);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	
	
	@PostMapping("/getCommunityRegions")
	public ResponseDTO<CommunityRegion> getCommunityRegions(@RequestBody GetCommunityRegionRequest getCommunityRegionRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityRegions method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityRegion> responseDTO = new ResponseDTO<CommunityRegion>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityRegions(getCommunityRegionRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	

	@PostMapping("/IdentifyUserType")
	public ResponseDTO<IdentifyUserTypeResponse> IdentifyUserType(//@RequestHeader(value = "accessToken") String accessToken,
										 @RequestBody  IdentifyUserTypeRequest identifyUserTypeRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside IdentifyUserType method");

		ResponseDTO<IdentifyUserTypeResponse> responseDTO = new ResponseDTO<IdentifyUserTypeResponse>();

		int httpStatusCode;

		//TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

		if(Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.IdentifyUserType(identifyUserTypeRequest, userDTO));
			responseDTO.setMessage("User Type Identified");
			
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PostMapping("/updateLoginPinResetTime")
	public ResponseDTO<String> updateLoginPinResetTime(@RequestBody UpdateLoginPinResetTimeRequest updateLoginPinResetTimeRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside UpdateResponderNotifications method");


		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();


		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateLoginPinResetTime(updateLoginPinResetTimeRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.Pin_Reset_Time_Updated);

			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		

	}
  
  
	@PostMapping("/getAssistedModelFlag")
	public ResponseDTO<Boolean> getAssistedModelFlag(@RequestBody GetAssistedModelFlagRequest getAssistedModelFlagRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside GetAssistedModelFlag method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<Boolean> responseDTO = new ResponseDTO<Boolean>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getAssistedModelFlag(getAssistedModelFlagRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_RESPONDER_NOTIFICATIONS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
  
	@PostMapping("/generateToken")
	public ResponseDTO<VerifyEmailPasswordResponse> generateToken(@RequestBody VerifyTokenRequest tokenRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside generateToken method");

		ResponseDTO<VerifyEmailPasswordResponse> responseDTO = new ResponseDTO<VerifyEmailPasswordResponse>();

		int httpStatusCode;

		if (Objects.nonNull(tokenRequest)) {

			communityService.generatePin(tokenRequest);
			responseDTO.setMessage(DashboardMessages.MSG_PIN_SUCCESSFUL_SENT);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside dashboardLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}
	@PostMapping("/verifyToken")
	public ResponseDTO<VerifyEmailPasswordResponse> verifyToken(@RequestBody VerifyTokenRequest tokenRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside generateToken method");

		ResponseDTO<VerifyEmailPasswordResponse> responseDTO = new ResponseDTO<VerifyEmailPasswordResponse>();

		int httpStatusCode;

		if (Objects.nonNull(tokenRequest)) {

			responseDTO.setData(communityService.verifyToken(tokenRequest));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_SUCCESSFUL_LOGIN);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside dashboardLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}
	
	@PostMapping("/addLayoutDetails")
	public ResponseDTO<String> addLayoutDetails(@RequestBody AddLayoutDetailsRequest addLayoutDetailsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addLayoutDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addLayoutDetails(addLayoutDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_ADD_LAYOUT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/updateLayoutDetails")
	public ResponseDTO<String> updateLayoutDetails(@RequestBody UpdateLayoutDetailsRequest updateLayoutDetailsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addLayoutDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateLayoutDetails(updateLayoutDetailsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_LAYOUT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/addCommunityProgramWise")
	public ResponseDTO<String> addCommunityProgramWise(@RequestBody AddCommunityProgramWiseRequest addCommunityProgramWiseRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addCommunityProgramWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addCommunityProgramWise(addCommunityProgramWiseRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_UPDATE_LAYOUT_DETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getCommunityProgramWise")
	public ResponseDTO<CommunityProgramWise> getCommunityProgramWise(@RequestBody GetCommunityProgramWiseRequest getCommunityProgramWiseRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityProgramWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityProgramWise> responseDTO = new ResponseDTO<CommunityProgramWise>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityProgramWise(getCommunityProgramWiseRequest, userDTO));
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getCommunityProgramAndLanguageWise")
	public ResponseDTO<CommunityProgramWise> getCommunityProgramAndLanguageWise(@RequestBody GetCommunityProgramWiseAndLanguageRequest getCommunityProgramWiseAndLanguageRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityProgramWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityProgramWise> responseDTO = new ResponseDTO<CommunityProgramWise>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityProgramAndLanguageWise(getCommunityProgramWiseAndLanguageRequest, userDTO));
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/addCommunityRegions")
	public ResponseDTO<String> addCommunityRegions(@RequestBody AddCommunityRegionRequest addCommunityRegionRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addCommunityRegions method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addCommunityRegions(addCommunityRegionRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/addCommunityProvince")
	public ResponseDTO<String> addCommunityProvince(@RequestBody AddCommunityProvinceRequest addCommunityProvinceRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside addCommunityProvince method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addCommunityProvince(addCommunityProvinceRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getCommunityProvince")
	public ResponseDTO<CommunityProvince> getCommunityProvince(@RequestBody GetCommunityProvinceRequest getCommunityProvinceRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityProvince method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<CommunityProvince> responseDTO = new ResponseDTO<CommunityProvince>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityProvince(getCommunityProvinceRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/setCommunityEvidenceCaptureFlags")
	public ResponseDTO<String> setCommunityEvidenceCaptureFlags(@RequestBody SetCommunityEvidenceCaptureFlagsRequest setCommunityEvidenceCaptureFlagsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside setCommunityEvidenceCaptureFlags method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.setCommunityEvidenceCaptureFlags(setCommunityEvidenceCaptureFlagsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getCommunityEvidenceCaptureFlags")
	public ResponseDTO<GetCommunityEvidenceCaptureFlagsResponse> getCommunityEvidenceCaptureFlags(@RequestBody GetCommunityEvidenceCaptureFlagsRequest getCommunityEvidenceCaptureFlagsRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityEvidenceCaptureFlags method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetCommunityEvidenceCaptureFlagsResponse> responseDTO = new ResponseDTO<GetCommunityEvidenceCaptureFlagsResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityEvidenceCaptureFlags(getCommunityEvidenceCaptureFlagsRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_GET_COMMUNITY_REGION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getGlobalFiltersForCommunity")
	public ResponseDTO<GetGlobalFiltersForCommunityResponse> getGlobalFiltersForCommunity(@RequestBody GetGlobalFiltersForCommunityRequest getGlobalFiltersForCommunityRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityEvidenceCaptureFlags method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetGlobalFiltersForCommunityResponse> responseDTO = new ResponseDTO<GetGlobalFiltersForCommunityResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getGlobalFiltersForCommunity(getGlobalFiltersForCommunityRequest, userDTO));
			responseDTO.setMessage("Global filters retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getOverviewContentWithGlobalFilters")
	public ResponseDTO<OverviewResponseWithGlobalFilters> getOverviewContentWithGlobalFilters(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetOverviewContentWithGlobalFiltersRequest getOverviewContentWithGlobalFiltersRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getUserCountForDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<OverviewResponseWithGlobalFilters> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getOverviewContentWithGlobalFilters(getOverviewContentWithGlobalFiltersRequest, userDTO));
			responseDTO.setMessage("content retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/setCommunityForCloning")
	public ResponseDTO<String> setCommunityForCloning(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody SetCommunityForCloningRequest setCommunityForCloningRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getUserCountForDashboard method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.setCommunityForCloning(setCommunityForCloningRequest, userDTO));
			responseDTO.setMessage("community now available for cloning");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/raiseJiraIssueForCommunity")
	public ResponseDTO<String> raiseJiraIssueForCommunity(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody RaiseJiraIssueForCommunityRequest raiseJiraIssueForCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside raiseJiraIssueForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.raiseJiraIssueForCommunity(raiseJiraIssueForCommunityRequest, userDTO));
			responseDTO.setMessage("issue raised successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }

	
	@PostMapping("/setJiraFeeedbackForCommunity")
	public ResponseDTO<String> setJiraFeeedbackForCommunity(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody SetJiraFeeedbackForCommunityRequest setJiraFeeedbackForCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside setJiraFeeedbackForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.setJiraFeeedbackForCommunity(setJiraFeeedbackForCommunityRequest, userDTO));
			responseDTO.setMessage("flag set successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	
	
	@PostMapping("/getJiraFeeedbackForCommunity")
	public ResponseDTO<JiraConfiguration> getJiraFeeedbackForCommunity(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetJiraFeeedbackForCommunityRequest getJiraFeeedbackForCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getJiraFeeedbackForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<JiraConfiguration> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getJiraFeeedbackForCommunity(getJiraFeeedbackForCommunityRequest, userDTO));
			responseDTO.setMessage("flag retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/setJiraFeeedbackAttachmnetForCommunity")
	public ResponseDTO<String> setJiraFeeedbackAttachmnetForCommunity(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody SetJiraFeeedbackAttachmnetForCommunityRequest setJiraFeeedbackAttachmnetForCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside SetJiraFeeedbackAttachmnetForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.setJiraFeeedbackAttachmnetForCommunity(setJiraFeeedbackAttachmnetForCommunityRequest, userDTO));
			responseDTO.setMessage("attachment set successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/getOperationalOverviewContent")
	public ResponseDTO<GetOperationalOverviewContentResponse> getOperationalOverviewContent(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetOperationalOverviewContentRequest getOperationalOverviewContentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getOperationalOverviewContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetOperationalOverviewContentResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getOperationalOverviewContent(getOperationalOverviewContentRequest, userDTO));
			responseDTO.setMessage("content fetched successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/getDemographicProfileContent")
	public ResponseDTO<GetDemographicProfileContentResponse> getDemographicProfileContent(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetDemographicProfileContentRequest getDemographicProfileContentRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getOperationalOverviewContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetDemographicProfileContentResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getDemographicProfileContent(getDemographicProfileContentRequest, userDTO));
			responseDTO.setMessage("content fetched successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/getOperationalOverviewContentWithGlobalFilters")
	public ResponseDTO<GetOperationalOverviewContentResponse> getOperationalOverviewContentWithGlobalFilters(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetOperationalOverviewContentWithGlobalFiltersRequest getOperationalOverviewContentWithGlobalFiltersRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("UserController - Inside getOperationalOverviewContent method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetOperationalOverviewContentResponse> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getOperationalOverviewContentWithGlobalFilters(getOperationalOverviewContentWithGlobalFiltersRequest, userDTO));
			responseDTO.setMessage("content fetched successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	@PostMapping("/getUserReportingThreshold")
	public ResponseDTO<Long> getUserReportingThreshold(// @RequestHeader(value = "accessToken")
																				// String accessToken,
			@RequestBody GetUserReportingThresholdRequest getUserReportingThresholdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getJiraFeeedbackForCommunity method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<Long> responseDTO = new ResponseDTO();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getUserReportingThreshold(getUserReportingThresholdRequest, userDTO));
			responseDTO.setMessage("value retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
  }
	
	
	@PostMapping("/addUpdateServerConfiguration")
	public ResponseDTO<String> addUpdateServerConfiguration(@RequestBody AddServerConfigurationRequest serverConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addServerConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addServerConfigurationByCommunityId(serverConfigurationRequest));
			responseDTO.setMessage(DashboardMessages.MSG_SERVER_ADDED + serverConfigurationRequest.getCommunityId());
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	@PostMapping("/getServerConfigurationByCommunityId")
	public ResponseDTO<List<ServerConfiguration>> getServerConfigurationByCommunityId(@RequestBody AddServerConfigurationRequest serverConfigurationRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addServerConfiguration method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<List<ServerConfiguration>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCommunityServerConfiguration(serverConfigurationRequest));
			responseDTO.setMessage("Retrived Server Configuration");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getPDFDataByCommunityId")
	public ResponseDTO<GetPDFDataByCommunityIdResponse> getPDFDataByCommunityId(@RequestBody GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPDFDataByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetPDFDataByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getPDFDataByCommunityId(getPDFDataByCommunityIdRequest));
			responseDTO.setMessage("PDF Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/serviceIndicatorWiseLineChart")
	public ResponseDTO<GetPDFDataByCommunityIdResponse> serviceIndicatorWiseLineChart(@RequestBody GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside serviceIndicatorWiseLineChart method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetPDFDataByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.serviceIndicatorWiseLineChart(getPDFDataByCommunityIdRequest));
			responseDTO.setMessage("serviceIndicatorWiseLineChart Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getCumulativeAndMonthWise")
	public ResponseDTO<GetPDFDataByCommunityIdResponse> getCumulativeAndMonthWise(@RequestBody GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getCumulativeAndMonthWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetPDFDataByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getCumulativeAndMonthWise(getPDFDataByCommunityIdRequest));
			responseDTO.setMessage("getCumulativeAndMonthWise Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getIndicatorWiseDemographicsByCommunityId")
	public ResponseDTO<GetIndicatorWiseDemographicsByCommunityIdResponse> getIndicatorWiseDemographicsByCommunityId(@RequestBody GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPDFDataByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetIndicatorWiseDemographicsByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getIndicatorWiseAgeGenderByCommunityId(getIndicatorCountQuestionWiseRequest));
			responseDTO.setMessage("PDF Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getGenderUserTypeAndTPT")
	public ResponseDTO<GetPDFDataByCommunityIdResponse> getGenderUserTypeAndTPT(@RequestBody GetPDFDataByCommunityIdRequest getPDFDataForTPTByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPDFDataByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetPDFDataByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getGenderUserTypeAndTPT(getPDFDataForTPTByCommunityIdRequest));
			responseDTO.setMessage("PDF Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getIndicatorsDistrictWise")
	public ResponseDTO<Map<String, List<Map<String, Long>>>> getIndicatorDistrictWise(@RequestBody GetDistrictWiseIndicatorRequest getDistrictWiseIndicatorRequest,HttpServletResponse httpServletResponse )
	{
		logger.info("CommunityController - Inside getIndicatorDistrictWise method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<Map<String, List<Map<String, Long>>>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getDistrictWiseIndicator(getDistrictWiseIndicatorRequest));
			responseDTO.setMessage("District Indicators");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	
		 
	}
	
	@PostMapping("/getGlobalFiltersForAllLanguages")
	public ResponseDTO<List<GetGlobalFiltersForCommunityResponse>> getGlobalFiltersForAllLanguages(@RequestBody GetGlobalFiltersForAllLanguagesRequest getGlobalFiltersForAllLanguagesRequest,
			HttpServletResponse httpServletResponse){
		
		logger.info("CommunityController - Inside getCommunityEvidenceCaptureFlags method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetGlobalFiltersForCommunityResponse>> responseDTO = new ResponseDTO<List<GetGlobalFiltersForCommunityResponse>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getGlobalFiltersForAllLanguages(getGlobalFiltersForAllLanguagesRequest, userDTO));
			responseDTO.setMessage("Global filters retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		
		
	}
	
	@PostMapping("/getFaciltyWiseCounter")
	public ResponseDTO<GetFacilityWiseCounterResponse> getFaciltyWiseCounter(@RequestBody GetFacilityWiseCounterRequest getFacilityWiseCounterRequest,HttpServletResponse httpServletResponse )
	{


		logger.info("CommunityController - Inside getFaciltyWiseCounter method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetFacilityWiseCounterResponse> responseDTO = new ResponseDTO<GetFacilityWiseCounterResponse>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getFaciltyWiseCounter(getFacilityWiseCounterRequest));
			responseDTO.setMessage("getFaciltyWiseCounter");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	
		 
	}
	
	
	@PostMapping("/getSocialIndicator")
	public ResponseDTO<GetPDFDataByCommunityIdResponse> getSocialIndicator(@RequestBody GetPDFDataByCommunityIdRequest getPDFDataForTPTByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getSocialIndicator method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<GetPDFDataByCommunityIdResponse> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getSocialIndicator(getPDFDataForTPTByCommunityIdRequest));
			responseDTO.setMessage("PDF Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addAutomatedRemainderWithQuestionnaire")
	public ResponseDTO<String> addAutomatedRemainderWithQuestionnaire(@RequestBody AddAutomatedRemainderWithQuestionnaireRequest addAutomatedRemainderWithQuestionnaireRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addAutomatedRemainderWithQuestionnaire method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.addAutomatedRemainderWithQuestionnaire(addAutomatedRemainderWithQuestionnaireRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_REMAINDER_SET);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/updateAutomatedRemainderWithQuestionnaire")
	public ResponseDTO<String> updateAutomatedRemainderWithQuestionnaire(@RequestBody UpdateAutomatedRemainderWithQuestionnaireRequest updateAutomatedRemainderWithQuestionnaireRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addAutomatedRemainderWithQuestionnaire method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<String> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.updateAutomatedRemainderWithQuestionnaire(updateAutomatedRemainderWithQuestionnaireRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_REMAINDER_SET);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getAutomatedRemainderWithQuestionnaire")
	public ResponseDTO<List<AutomatedRemainder>> getAutomatedRemainderWithQuestionnaire(@RequestBody GetAutomatedRemainderWithQuestionnaireRequest getAutomatedRemainderWithQuestionnaireRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getAutomatedRemainderWithQuestionnaire method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<List<AutomatedRemainder>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getAutomatedRemainderWithQuestionnaire(getAutomatedRemainderWithQuestionnaireRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_REMAINDER_SET);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/removeGlobalFilterApplicantFilterReportLineListCacheData")
	public ResponseDTO<String> removeGlobalFilterApplicantFilterReportLineListCacheData(HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside removeGlobalFilterApplicantFilterReportLineListCacheData method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(communityService.removeGlobalFilterApplicantFilterReportLineListCacheData());
					responseDTO.setMessage("removeGlobalFilterApplicantFilterReportLineListCacheData Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}

	
	@PostMapping("/removePDFDataFromCache")
	public ResponseDTO<String> removePDFDataFromCache(HttpServletResponse httpServletResponse) throws JsonProcessingException {

		logger.info("CommunityController - Inside removePDFDataFromCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(communityService.removePDFDataFromCache());
					responseDTO.setMessage("removePDFDataFromCache Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	@PostMapping("/removePDFDataFromCacheByCommunityId")
	public ResponseDTO<String> removePDFDataFromCache(@RequestBody GetIconByCommunityIdRequest communityId,HttpServletResponse httpServletResponse) throws JsonProcessingException {

		logger.info("CommunityController - Inside removePDFDataFromCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(communityService.removePDFDataFromCacheByCommunityId(communityId.getCommunityId(),communityId.getHardReload(),communityId.getRoleId(),communityId.getSelectedOption(),communityId.getSyncCommunityExcel(),communityId.getSyncServiceExcel(),communityId.getSyncReportExcel()));
					responseDTO.setMessage("removePDFDataFromCache Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}

	
	@PostMapping("/hardremovePDFDataFromCache")
	public ResponseDTO<String> hardremovePDFDataFromCache(HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside removePDFDataFromCache method");
		// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO(); 

				ResponseDTO<String> responseDTO = new ResponseDTO<String>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(communityService.hardremovePDFDataFromCache());
					responseDTO.setMessage("removePDFDataFromCache Cache Removal Done");
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	}
	
    @PostMapping("/getUserLocationByServiceIndicators")
	public ResponseDTO<GetUserLocationByServiceQuestionIdResponse> getUserLocationByServiceIndicator(
										 @RequestBody @Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest,
										 HttpServletResponse httpServletResponse) throws Exception{

		logger.info("CommunityController - Inside getUserLocationByServiceQuestionId method");

		ResponseDTO<GetUserLocationByServiceQuestionIdResponse> responseDTO = new ResponseDTO<GetUserLocationByServiceQuestionIdResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getUserLocationByServiceIndicator(getUserLocationByServiceQuestionIdRequest));
			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
			httpStatusCode = HttpStatus.OK.value();
			} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    
    
    @PostMapping("/aaaqIndicatorWise")
	public ResponseDTO<AAAQIndicatorWiseResponse> aaaqIndicatorWise(@RequestBody @Valid GetPDFDataByCommunityIdRequest getAAAQIndicatorChart,
										 HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside aaaqIndicatorWise method");

		ResponseDTO<AAAQIndicatorWiseResponse> responseDTO = new ResponseDTO<AAAQIndicatorWiseResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.aaaqIndicatorWise(getAAAQIndicatorChart));
			responseDTO.setMessage("Retrieved New Mapped Indicator Wise Data");
			httpStatusCode = HttpStatus.OK.value();
			} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getUserLocationForHighChartByServiceIndicator")
	public ResponseDTO<Map<String,Map<String,Long>>> getUserLocationForHighChartByServiceIndicator1(
										 @RequestBody @Valid GetPDFDataByCommunityIdRequest getUserLocationByServiceQuestionIdRequest,
										 HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getUserLocationByServiceQuestionId method");

		ResponseDTO<Map<String,Map<String,Long>>> responseDTO = new ResponseDTO<>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if(Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getUserLocationForHighChartByServiceIndicator1(getUserLocationByServiceQuestionIdRequest));
			responseDTO.setMessage(AppMessages.MSG_COMMUNITY_NEARME_COUNT_SERVICE_ID);
			httpStatusCode = HttpStatus.OK.value();
			} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}
		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getUserActivityByDate")
	public List<UserLoggedActivity> getUserActivityByDate(@RequestBody
			GetLoggedOutFlagRequest getLoggedOutFlagRequest,
										 HttpServletResponse httpServletResponse) {
    	
    	return communityService.getUserActivityByDate(getLoggedOutFlagRequest)  ;  	
    		
    }
    @PostMapping("/setLoggedFlag")
	public void setLoggedFlag(@RequestBody
			GetLoggedOutFlagRequest getLoggedOutFlagRequest,
										 HttpServletResponse httpServletResponse) {
    	
    	 communityService.setUserLoggedOut(getLoggedOutFlagRequest.getCommunityId(),getLoggedOutFlagRequest.getUserId(),getLoggedOutFlagRequest.getUserLoggedOut(),getLoggedOutFlagRequest.getUserName(),new Date()); 	
    		
    }
    
    @PostMapping("/addHybridLocationComponent")
	public ResponseDTO<String> addHybridLocationComponent(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddHybridLocationComponentRequest addHybridLocationComponentRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside addHybridLocationComponentRequest method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.addHybridLocationComponent(addHybridLocationComponentRequest, userDTO));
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
    
    @PostMapping("/getHybridLocationComponent")
	public ResponseDTO<GetHybridLocationComponentResponse> getHybridLocationComponent(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid GetHybridLocationComponentRequest getHybridLocationComponentRequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getHybridLocationComponentRequest method");

		ResponseDTO<GetHybridLocationComponentResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getHybridLocationComponent(getHybridLocationComponentRequest, userDTO));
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
    
    @PostMapping("/addMandEJson")
	public ResponseDTO<MandE> addMandEJson(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid GetMandERequest GetMandERequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getHybridLocationComponentRequest method");

		ResponseDTO<MandE> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			//responseDTO.setData(communityService.addMandEJson(GetMandERequest));
			responseDTO.setMessage(communityService.addMandEJson(GetMandERequest));
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getMandEdata")
	public ResponseDTO<List<MandE>> getMandEdata(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid GetMandERequest getMandERequest, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getHybridLocationComponentRequest method");

		ResponseDTO<List<MandE>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getMandEdata());
			responseDTO.setMessage("Data fetched");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
    
    @PostMapping("/getMandEdataBycommunityId")
	public ResponseDTO<List<MandE>> getMandEdataBycommunityId(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid GetMandERequest GetMandERequestt, HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getHybridLocationComponentRequest method");

		ResponseDTO<List<MandE>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(communityService.getMandEdataBycommunityId(GetMandERequestt));
			responseDTO.setMessage("Data fetch");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/removeMobileCacheData")
	public ResponseDTO<String> removeMobileDataFromCache(@RequestBody GetIconByCommunityIdRequest communityId,HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside removeMobileDataFromCache method");
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.removeMobileCacheData(communityId.getCommunityId()));
			responseDTO.setMessage("removeMobileCacheData Cache Removal Done");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getTBPeopleCount")
	public ResponseDTO<Map<String,Long>> getTBPeopleCount(@RequestBody GetPDFDataByCommunityIdRequest getIndicatorCountQuestionWiseRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("CommunityController - Inside getPDFDataByCommunityId method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();
		
		ResponseDTO<Map<String,Long>> responseDTO = new ResponseDTO<>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(communityService.getTBPeopleCount(getIndicatorCountQuestionWiseRequest));
			responseDTO.setMessage("PDF Data Retrieved");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/assistedModelUserLogin")
	public ResponseDTO<JSONObject> assistedModelUserLogin(@RequestBody AssistedModelLoginRequest loginRequest,
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("CommunityController - Inside dashboardLogin method");

		ResponseDTO<JSONObject> responseDTO = new ResponseDTO<JSONObject>();

		int httpStatusCode;

		if (Objects.nonNull(loginRequest)) {

			responseDTO.setData(communityService.assistedModelUserLogin(loginRequest));
			responseDTO.setMessage(DashboardMessages.MSG_ASSISTEDMODEL_LOGIN);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("CommunityController - Inside dashboardLogin method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;

	}
	
	
	@PostMapping("/getAllCommunityIds")
	public ResponseDTO<List<String>> getAllCommunityIds(HttpServletResponse httpServletResponse) {

	    logger.info("CommunityController - Inside getAllCommunityIds method");

	    ResponseDTO<List<String>> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        List<String> communityIds = communityService.getAllCommunityIds();
	        responseDTO.setData(communityIds);
	        responseDTO.setMessage("Community IDs retrieved successfully.");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        logger.error("Error occurred while retrieving community IDs", e);
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	        responseDTO.setMessage("Failed to retrieve community IDs.");
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}


	
	@PostMapping("/getAllCommunityDetails")
	public ResponseDTO<List<GetCommunityDetailsResponse>> getAllCommunityDetails(HttpServletResponse httpServletResponse) {

	    logger.info("CommunityController - Inside getAllCommunityDetails method");

	    ResponseDTO<List<GetCommunityDetailsResponse>> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        List<GetCommunityDetailsResponse> communityDetails = communityService.getAllCommunityDetails();
	        
	        responseDTO.setData(communityDetails);
	        responseDTO.setMessage("Community details retrieved successfully.");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        responseDTO.setMessage("Error retrieving community details: " + e.getMessage());
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}

	
	@PostMapping("/getServiceMetaDataForCommunity")
    public ResponseDTO<GetServiceMetaDataResponse> getServiceMetaDataForCommunity(@RequestBody @Valid 
    		GetServiceMetaDataRequest request,
            HttpServletResponse httpServletResponse) {

        logger.info("CommunityController - Inside getServiceMetaDataForCommunity method");

        ResponseDTO<GetServiceMetaDataResponse> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        try {
        	GetServiceMetaDataResponse metaDataResponse = communityService.getServiceMetaDataForCommunity(request);
            responseDTO.setData(metaDataResponse);
            responseDTO.setMessage("Service metadata retrieved successfully.");
            httpStatusCode = HttpStatus.OK.value();
        } catch (Exception e) {
            responseDTO.setMessage("Error retrieving service metadata: " + e.getMessage());
            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
    }

	@GetMapping(value = "/downloadTemplate")
    public ResponseEntity<ServiceExcelGenerationResponse> downloadExcelTemplate(@RequestParam String communityId) {
        try {
            ServiceExcelGenerationResponse response = communityService.downloadTemplate(communityId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

	@PostMapping(value = "/uploadTranslationsExcel", consumes = { "multipart/form-data" })
	public ResponseEntity<String> uploadTranslationsExcel(@RequestParam MultipartFile file,
			@RequestParam String communityId, @RequestParam String labelType) {

		try {
			if (file.isEmpty()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File is empty");
			}

			UserDTO userDTO = new UserDTO();
			communityService.processUploadedExcelForTranslations(file, communityId, labelType, userDTO);

			return ResponseEntity.status(HttpStatus.OK).body("Translations processed successfully");

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
		}
	}
	
	@PostMapping("/getSurveyMetaDataForCommunity")
	public ResponseDTO<GetSurveyMetaDataResponse> getSurveyMetaDataForCommunity(
	        @RequestBody @Valid GetSurveyMetaDataRequest request,
	        HttpServletResponse httpServletResponse) {

	    logger.info("CommunityController - Inside getSurveyMetaDataForCommunity method");

	    ResponseDTO<GetSurveyMetaDataResponse> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        GetSurveyMetaDataResponse metaDataResponse = communityService.getSurveyMetaDataForCommunity(request);
	        responseDTO.setData(metaDataResponse);
	        responseDTO.setMessage("Survey metadata retrieved successfully.");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        responseDTO.setMessage("Error retrieving survey metadata: " + e.getMessage());
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}

	
	@PostMapping("/updateDuplicateMapping")
	public ResponseDTO<String> updateDuplicateMapping(
	        @RequestBody @Valid GetSurveyMetaDataRequest request,
	        HttpServletResponse httpServletResponse) {

	    logger.info("CommunityController - Inside updateDuplicateMapping method");

	    ResponseDTO<String> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	        String response = communityService.updateDuplicateMapping(request.getCommunityId());
	        responseDTO.setData(response);
	        responseDTO.setMessage("Updated Duplicate Indicator");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        responseDTO.setMessage("Error Updating Duplicate Indicator" + e.getMessage());
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}
	
	@PostMapping("/getSocialCascadeAndTBIndicator")
	public ResponseDTO<Map<String,Map<String,String>>> getSocialCascadeAndTBIndicator(
	        @RequestBody @Valid GetSurveyMetaDataRequest request,
	        HttpServletResponse httpServletResponse) {

	    logger.info("CommunityController - Inside getSocialCascadeAndTBIndicator method");

	    ResponseDTO<Map<String,Map<String,String>>> responseDTO = new ResponseDTO<>();
	    int httpStatusCode;

	    try {
	    	Map<String,Map<String,String>> response = communityService.getSocialCascadeAndTBIndicator(request.getCommunityId());
	        responseDTO.setData(response);
	        responseDTO.setMessage("getSocialCascadeAndTBIndicator Indicator");
	        httpStatusCode = HttpStatus.OK.value();
	    } catch (Exception e) {
	        responseDTO.setMessage("Error getSocialCascadeAndTBIndicator " + e.getMessage());
	        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	    }

	    httpServletResponse.setStatus(httpStatusCode);
	    responseDTO.setStatus(httpStatusCode);

	    return responseDTO;
	}
	
	
	@PostMapping("/updateStaticCount")
	public ResponseDTO<String> updateStaticCount(
	        @RequestBody @Valid GetSurveyMetaDataRequest request,
	        HttpServletResponse httpServletResponse) {
		 ResponseDTO<String> responseDTO = new ResponseDTO<>();
		 responseDTO.setMessage(communityService.updateStaticCount(request));
		
		return responseDTO;
	}
	
	
	@PostMapping("/deleteKeyFromStaticCount")
	public ResponseDTO<String> deleteKeyFromStaticCount(
	        @RequestBody @Valid GetSurveyMetaDataRequest request,
	        HttpServletResponse httpServletResponse) {

	    ResponseDTO<String> responseDTO = new ResponseDTO<>();
	    responseDTO.setMessage(communityService.deleteKeyFromStaticCount(request));
	    return responseDTO;
	}
	
	
	@PostMapping("/getStatiCount")
	public ResponseEntity<?> getCount(@RequestBody GetSurveyMetaDataRequest request) {
	    StaticCount data = communityService.getStaticCountByCommunityId(request.getCommunityId(),request.getSurveyCategory());

	    if (data == null) {
	        return ResponseEntity.status(404).body(Map.of("message", "No data found for this communityId"));
	    }

	    return ResponseEntity.ok(data);
	}
	
	
	
	
	
}