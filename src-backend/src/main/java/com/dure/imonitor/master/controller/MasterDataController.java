package com.dure.imonitor.master.controller;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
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

import com.dure.imonitor.community.dto.MasterLanguageDTO;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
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
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.rasabot.dto.BotDatabaseDetailsDTO;
import com.dure.imonitor.rasabot.model.BotDatabaseDetails;
import com.dure.imonitor.rasabot.request.GetBotDatabaseDetailsRequest;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.request.GetUserDatafromFirebaseRequest;
import com.dure.imonitor.user.request.UserRewardExcelGenerationRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONArray;

@RestController
@RequestMapping("/v1.0/master")
public class MasterDataController {

	private static final Logger logger = LogManager.getLogger(MasterDataController.class);

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@Autowired
	MasterDataService masterDataService;

	@PostMapping("/addMasterContentType")
	public ResponseDTO<MasterContentTypeDTO> addMasterContentType(
			@RequestBody MasterContentTypeDTO masterContentTypeDTO, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterContentType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterContentTypeDTO> responseDTO = new ResponseDTO<MasterContentTypeDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterContentType(masterContentTypeDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_MASTER_CONTENTYPE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateMasterContentType")
	public ResponseDTO<MasterContentTypeDTO> updateMasterContentType(
			@RequestBody MasterContentTypeDTO masterContentTypeDTO, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside updateMasterContentType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterContentTypeDTO> responseDTO = new ResponseDTO<MasterContentTypeDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.updateMasterContentType(masterContentTypeDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_MASTER_CONTENTYPE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterContentTypeList")
	public ResponseDTO<List<GetMasterContentTypeList>> getMasterContentTypeList(
			HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterContentTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetMasterContentTypeList>> responseDTO = new ResponseDTO<List<GetMasterContentTypeList>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterContentTypeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CONTENT_TYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addMasterCaseStatus")
	public ResponseDTO<MasterCaseStatusDTO> addMasterCaseStatus(@RequestBody MasterCaseStatusDTO masterCaseStatusDTO,
			HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterCaseStatus method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterCaseStatusDTO> responseDTO = new ResponseDTO<MasterCaseStatusDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterCaseStatus(masterCaseStatusDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_MASTER_CASESTATUS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateMasterCaseStatus")
	public ResponseDTO<MasterCaseStatusDTO> updateMasterCaseStatus(@RequestBody MasterCaseStatusDTO masterCaseStatusDTO,
			HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside updateMasterCaseStatus method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterCaseStatusDTO> responseDTO = new ResponseDTO<MasterCaseStatusDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.updateMasterCaseStatus(masterCaseStatusDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_MASTER_CASESTATUS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterCaseStatusList")
	public ResponseDTO<List<GetMasterCaseStatusList>> getMasterCaseStatusList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterCaseStatusList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetMasterCaseStatusList>> responseDTO = new ResponseDTO<List<GetMasterCaseStatusList>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterCaseStatusList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CASE_STATUS_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addMasterCommunityType")
	public ResponseDTO<MasterCommunityTypeDTO> addMasterCommunityType(
			@RequestBody MasterCommunityTypeDTO masterCommunityTypeDTO, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterCommunityType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterCommunityTypeDTO> responseDTO = new ResponseDTO<MasterCommunityTypeDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterCommunityType(masterCommunityTypeDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_MASTER_CONTENTYPE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateMasterCommunityType")
	public ResponseDTO<MasterCommunityTypeDTO> updateMasterCommunityType(
			@RequestBody MasterCommunityTypeDTO masterCommunityTypeDTO, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside updateMasterCommunityType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterCommunityTypeDTO> responseDTO = new ResponseDTO<MasterCommunityTypeDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.updateMasterCommunityType(masterCommunityTypeDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_MASTER_CONTENTYPE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterCommunityTypeList")
	public ResponseDTO<List<GetMasterCommunityTypeList>> getMasterCommunityTypeList(
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("MasterController - Inside getMasterCommunityTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetMasterCommunityTypeList>> responseDTO = new ResponseDTO<List<GetMasterCommunityTypeList>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterCommunityTypeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CONTENT_TYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("MasterController - Inside getMasterCommunityTypeList method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getLanguageAndMasterCommunityTypeList")
	public ResponseDTO<GetLangAndMstCommunityTypeList> getLanguageAndMasterCommunityTypeList(
			HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("MasterController - Inside getMasterCommunityTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<GetLangAndMstCommunityTypeList> responseDTO = new ResponseDTO<GetLangAndMstCommunityTypeList>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getLanguageAndMasterCommunityTypeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CONTENT_TYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info("MasterController - Inside getMasterCommunityTypeList method time taken "
				+ stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getMasterTemplateList")
	public ResponseDTO<List<MasterTemplateDTO>> getMasterTemplateList(HttpServletResponse httpServletResponse) {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		logger.info("MasterController - Inside getMasterTemplateList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterTemplateDTO>> responseDTO = new ResponseDTO<List<MasterTemplateDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterTemplateList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_TEMPLATE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);
		stopWatch.stop();
		logger.info(
				"MasterController - Inside getMasterTemplateList method time taken " + stopWatch.getTotalTimeMillis());
		return responseDTO;
	}

	@PostMapping("/getMasterRoleTypeList")
	public ResponseDTO<List<MasterRoleTypeDTO>> getMasterRoleTypeList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterRoleTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterRoleTypeDTO>> responseDTO = new ResponseDTO<List<MasterRoleTypeDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterRoleTypeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_ROLE_TYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterChannelTypeList")
	public ResponseDTO<List<MasterChannelTypeDTO>> getMasterChannelTypeList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterChannelTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterChannelTypeDTO>> responseDTO = new ResponseDTO<List<MasterChannelTypeDTO>>();

		int httpStatusCode;

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterChannelTypeList(userDTO));

			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CHANNEL_TYPE_LIST);

			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterConfiguarationTimeList")
	public ResponseDTO<List<MasterConfiguarationTimeDTO>> getMasterConfiguarationTimeList(
			HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterConfiguarationTimeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterConfiguarationTimeDTO>> responseDTO = new ResponseDTO<List<MasterConfiguarationTimeDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterConfiguarationTimeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CONFIGUARATION_TIME_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterViewTypeList")
	public ResponseDTO<List<GetMasterViewTypeList>> getMasterViewTypeList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterViewTypeList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<GetMasterViewTypeList>> responseDTO = new ResponseDTO<List<GetMasterViewTypeList>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(masterDataService.getMasterViewTypeList(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_VIEWTYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterTriggerWords")
	public ResponseDTO<MasterTriggerWordsForBot> getMasterTriggerWords(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterTriggerWords method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterTriggerWordsForBot> responseDTO = new ResponseDTO<MasterTriggerWordsForBot>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterTriggerWords(userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_MASTER_CONTENT_TYPE_LIST);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterSupportList")
	public ResponseDTO<List<MasterSupportDTO>> getMasterSupportList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterSupportList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterSupportDTO>> responseDTO = new ResponseDTO<List<MasterSupportDTO>>();

		int httpStatusCode;

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterSupportList(userDTO));

			responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterCategoryList")
	public ResponseDTO<List<MasterCategoryDTO>> getMasterCategoryList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterCategoryList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterCategoryDTO>> responseDTO = new ResponseDTO<List<MasterCategoryDTO>>();

		int httpStatusCode;

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterCategoryList(userDTO));

			responseDTO.setMessage(DashboardMessages.GET_MASTER_CATEGORY_LIST);

			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	
	@PostMapping("/addMasterLanguage")
	public ResponseDTO<String> addMasterLanguage(
			@RequestBody AddMasterLanguageRequest addMasterLanguageRequest, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterContentType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterLanguage(addMasterLanguageRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.ADD_LANGUAGE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/updateMasterLanguage")
	public ResponseDTO<String> updateMasterLanguage(
			@RequestBody UpdateMasterLanguageRequest updateMasterLanguageRequest, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterContentType method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.updateMasterLanguage(updateMasterLanguageRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.UPDATE_LANGUAGE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getMasterLanguageList")
	public ResponseDTO<List<MasterLanguageDTO>> getMasterLanguageList(
			HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterLanguageList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterLanguageDTO>> responseDTO = new ResponseDTO<List<MasterLanguageDTO>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterLanguageList(userDTO));
			responseDTO.setMessage(DashboardMessages.GET_LANGUAGE);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	@PostMapping("/getCategoryTypeList")
	public ResponseDTO<List<CategoryType>> getCategoryTypeList(@RequestBody GetCategoryTypeRequest getCategoryTypeRequest,HttpServletResponse httpServletResponse){
	
		logger.info("MasterDataController - Inside getCategoryTypeList method");

        ResponseDTO<List<CategoryType>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(masterDataService.getCategoryTypeList(getCategoryTypeRequest, userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_CATEGORY_TYPE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
		
	}
	
	@PostMapping("/addBotDatabaseDetails")
	public ResponseDTO<BotDatabaseDetailsDTO> addBotDatabaseDetails(
			@RequestBody BotDatabaseDetailsDTO botDatabaseDetailsDTO, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addBotDatabaseDetails method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<BotDatabaseDetailsDTO> responseDTO = new ResponseDTO<BotDatabaseDetailsDTO>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addBotDatabaseDetails(botDatabaseDetailsDTO, userDTO));
			responseDTO.setMessage(DashboardMessages.ADD_BOT_DATABASEDETAILS);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PutMapping("/updateBotDatabaseDetails")
	public ResponseDTO<BotDatabaseDetailsDTO> updateBotDatabaseDetails(
			@RequestBody BotDatabaseDetailsDTO botDatabaseDetailsDTO, HttpServletResponse httpServletResponse) {

		
				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<BotDatabaseDetailsDTO> responseDTO = new ResponseDTO<BotDatabaseDetailsDTO>();

				int httpStatusCode;
				if (Objects.nonNull(userDTO)) {
				
					responseDTO.setData(masterDataService.updateBotDatabaseDetails(botDatabaseDetailsDTO, userDTO));
					responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_UPDATE_BOT_DATABASEDETAILS);
					httpStatusCode = HttpStatus.OK.value();
					
				} else {
					
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
	
}
	@PostMapping("/getBotDatabaseDetails")
	public ResponseDTO<List<BotDatabaseDetails>> getBotDetails(@RequestBody GetBotDatabaseDetailsRequest getBotDatabaseDetailsRequest,
			HttpServletResponse httpServletResponse) {

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<BotDatabaseDetails>> responseDTO = new ResponseDTO<List<BotDatabaseDetails>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getBotDetailsList(getBotDatabaseDetailsRequest,userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_BOT_DETAILSLIST);
			httpStatusCode = HttpStatus.OK.value();
			
		} else {
			
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getMasterTimeZone")
	public ResponseDTO<List<MasterTimeZoneDTO>> getMasterTimeZone(HttpServletResponse httpServletResponse){
		
		logger.info("MasterDataController - Inside getMasterTimeZone method");

        ResponseDTO<List<MasterTimeZoneDTO>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);
	
        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(masterDataService.getMasterTimeZone(userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_TIMEZONE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
		
	}

	
	@PostMapping("/getMasterPageList")
	public ResponseDTO<List<MasterPageDTO>> getMasterPageList(HttpServletResponse httpServletResponse){
		
		logger.info("MasterDataController - Inside getMasterPageList method");

        ResponseDTO<List<MasterPageDTO>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);
	
        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(masterDataService.getMasterPageList(userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_PAGE);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
		
	}

	
	@PostMapping("/getMasterProviderList")
	public ResponseDTO<List<MasterProviderDTO>> getMasterProviderList(HttpServletResponse httpServletResponse){
		
		logger.info("MasterDataController - Inside getMasterProviderList method");

        ResponseDTO<List<MasterProviderDTO>> responseDTO = new ResponseDTO<>();
        int httpStatusCode;

        //TODO: Need to uncomment once Token is Generated
        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);
	
        if(Objects.nonNull(userDTO)) {

            responseDTO.setData(masterDataService.getMasterProviderList(userDTO));
            responseDTO.setMessage(DashboardMessages.MSG_GET_PROVIDER);
            httpStatusCode = HttpStatus.OK.value();

        } else {
            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
        }

        httpServletResponse.setStatus(httpStatusCode);
        responseDTO.setStatus(httpStatusCode);

        return responseDTO;
		
	}
	
	@PostMapping("/addMasterProgram")
	public ResponseDTO<String> addMasterProgram(
			@RequestBody AddMasterProgramRequest addMasterProgramRequest, HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside addMasterProgram method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterProgram(addMasterProgramRequest, userDTO));
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getMasterProgramList")
	public ResponseDTO<List<MasterProgram>> getMasterProgram(
			 HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterProgramList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<MasterProgram>> responseDTO = new ResponseDTO<List<MasterProgram>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterProgram(userDTO));
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/addMasterPages")
	public ResponseDTO<String> addMasterPages(@RequestBody AddMasterPagesRequest addMasterPagesRequest,
			 HttpServletResponse httpServletResponse)
	{

		logger.info("MasterController - Inside addMasterPages method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.addMasterPages(addMasterPagesRequest,userDTO));
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getMasterPagestList")
	public ResponseDTO<MasterPagesListResponse> getMasterPagesList(HttpServletResponse httpServletResponse) {

		logger.info("MasterController - Inside getMasterPagesList method");

		// TODO: Need to define logic for token generation
		UserDTO userDTO = new UserDTO();

		ResponseDTO<MasterPagesListResponse> responseDTO = new ResponseDTO<MasterPagesListResponse>();

		int httpStatusCode;

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(masterDataService.getMasterPagesList(userDTO));

			responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	  @PostMapping("/addMasterISOCountryMapping") public ResponseDTO<String>
	  addMasterISOCountryMapping(@RequestBody AddMasterISOCountryMappingRequest
	  addMasterISOCountryMappingRequest, HttpServletResponse httpServletResponse) {
	  
	  logger.info("MasterController - Inside addMasterISOCountryMapping method");
	  
	  // TODO: Need to define logic for token generation
	  UserDTO userDTO = new UserDTO();
	  
	  ResponseDTO<String> responseDTO = new ResponseDTO<String>();
	  
	  int httpStatusCode; if (Objects.nonNull(userDTO)) {
	  
	  responseDTO.setData(masterDataService.addMasterISOCountryMapping(
	  addMasterISOCountryMappingRequest,userDTO));
	  httpStatusCode =  HttpStatus.OK.value(); 
	  }
	  else
	  {
		  httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	  responseDTO.setMessage(ErrorMessages.UNAUTHORIZED); }
	  
	  httpServletResponse.setStatus(httpStatusCode);
	  responseDTO.setStatus(httpStatusCode);
	  
	  return responseDTO; }
	  
	  @PostMapping("/getMasterISOCountryList")
		public ResponseDTO<List<CountryISOMapping>> getMasterISOCountryList(@RequestBody GetMasterISOCountryListRequest getMasterISOCountryListRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterPagesList method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<CountryISOMapping> > responseDTO = new ResponseDTO<List<CountryISOMapping> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterISOCountryList(getMasterISOCountryListRequest,userDTO));

				responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
	  @PostMapping("/getMasterISOProvinceList")
		public ResponseDTO<List<ProvinceISOMapping>> getMasterISOProvinceList(@RequestBody GetMasterISOProvinceListRequest getMasterISOProvinceListRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterPagesList method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<ProvinceISOMapping> > responseDTO = new ResponseDTO<List<ProvinceISOMapping> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterISOProvinceList(getMasterISOProvinceListRequest,userDTO));

				responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
	
	  @GetMapping("getServiceStatus")
	  public ResponseEntity<String> Message() {
	      return new ResponseEntity<>("The server is on", HttpStatus.OK);
	  }

	  
	  @PostMapping("/addMasterFacilitySurveyMapping")
		public ResponseDTO<String> addMasterFacilitySurveyMapping(
				@RequestBody AddMasterFacilitySurveyMappingRequest addMasterFacilitySurveyMappingRequest, HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside addMasterFacilitySurveyMapping method");

			
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.addMasterFacilitySurveyMapping(addMasterFacilitySurveyMappingRequest, userDTO));
				responseDTO.setMessage(DashboardMessages.MSG_DASHBOARD_ADD_MASTER_CONTENTYPE);
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	  
	  @PostMapping("/getMasterFacilitySurveyMapping")
			public ResponseDTO<List<MasterFacilitySurveyLinking>> getMasterFacilitySurveyMapping(@RequestBody GetMasterFacilitySurveyMappingtRequest getMasterFacilitySurveyMappingRequest,HttpServletResponse httpServletResponse) {

				logger.info("MasterController - Inside getMasterPagesList method");

				// TODO: Need to define logic for token generation
				UserDTO userDTO = new UserDTO();

				ResponseDTO<List<MasterFacilitySurveyLinking> > responseDTO = new ResponseDTO<List<MasterFacilitySurveyLinking> >();

				int httpStatusCode;

				if (Objects.nonNull(userDTO)) {

					responseDTO.setData(masterDataService.getMasterFacilitySurveyMapping(getMasterFacilitySurveyMappingRequest,userDTO));

					responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

					httpStatusCode = HttpStatus.OK.value();
					
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}

				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);

				return responseDTO;
			}
	  
		@GetMapping("/getMasterCountryList")
		public ResponseDTO<List<MasterCountry>> getMasterCountryList(
				HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterCountryList method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterCountry>> responseDTO = new ResponseDTO<List<MasterCountry>>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getAllMasterCountry(userDTO));
				responseDTO.setMessage("MASTER COUNTRY LIST FETCHED");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		@PostMapping("/getMasterProvinceByCountryId")
		public ResponseDTO<List<MasterProvince>> getMasterProvinceByCountryId(@RequestBody  MasterProvincerequest masterProvincerequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterPagesList method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterProvince> > responseDTO = new ResponseDTO<List<MasterProvince> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterProvinceByCountryId(masterProvincerequest, userDTO));

				responseDTO.setMessage(DashboardMessages.GET_MASTER_SUPPORT_LIST);

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		@PostMapping("/getMasterDistrictByCountryIdAndProvinceId")
		public ResponseDTO<List<MasterDistrict>> getMasterProvinceByCountryId(@RequestBody  MasterDistrictrequest masterDistrictrequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterDistrictByCountryIdAndProvinceId method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterDistrict> > responseDTO = new ResponseDTO<List<MasterDistrict> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterDistrictsByCountryIdAndProvinceId(masterDistrictrequest, userDTO));

				responseDTO.setMessage("getMasterDistrictByCountryIdAndProvinceId");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/getMasterLocationDataByCountryIds")
		public ResponseDTO<JSONArray> getMasterLocationDataByCountryIds(@RequestBody  MasterLocationDataByCountryIdRequest masterLocationDataByCountryIdRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterDistrictByCountryIdAndProvinceId method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterLocationDataByCountryIds(masterLocationDataByCountryIdRequest, userDTO));

				responseDTO.setMessage("getMasterDistrictByCountryIdAndProvinceId");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/removeMasterDataCache")
		public ResponseDTO<String> removeMasterDataCache(HttpServletResponse httpServletResponse) {

			logger.info("CaseSetController - Inside removeServiceCache method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<String> responseDTO = new ResponseDTO<String>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						responseDTO.setData(masterDataService.removeMasterDataCache());
						responseDTO.setMessage("Master Data Cache Removal Done");
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}

		@PostMapping("/getMasterCountryByCommunityIDandLevelIdandIso")
		public ResponseDTO<List<MasterCountryCommunitywise> > getMasterCountryCommunitywise(@RequestBody  MasterCountryCommunitywiseRequest masterCountryCommunitywiseRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterCountryByCommunityIDandLevelIdandIso method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterCountryCommunitywise> > responseDTO = new ResponseDTO<List<MasterCountryCommunitywise> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterCountryCommunitywise(masterCountryCommunitywiseRequest, userDTO));

				responseDTO.setMessage("getMasterCountryByCommunityIDandLevelIdandIso");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/getMasterProvinceByCommunityIDandLevelIdandIso")
		public ResponseDTO<List<MasterProvinceCommunitywise> > getMasterProvinceCommunitywise(@RequestBody  MasterProvinceCommunitywiseRequest masterProvinceCommunitywiseRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterCountryByCommunityIDandLevelIdandIso method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterProvinceCommunitywise> > responseDTO = new ResponseDTO<List<MasterProvinceCommunitywise> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterProvinceCommunitywise(masterProvinceCommunitywiseRequest, userDTO));

				responseDTO.setMessage("getMasterProvinceByCommunityIDandLevelIdandIso");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	  
		@PutMapping("/updateAndAddMasterCountryCommunityWise")
		public ResponseDTO<String> updateAndAddMasterCountryCommunityWise(@RequestBody MasterCountryCommunityWiseDTO masterCountryCommunityWiseDTO,
				HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside updateMasterCountryCommunityWiseDTO method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.updateAndAddMasterCountryCommunityWise(masterCountryCommunityWiseDTO, userDTO));
				responseDTO.setMessage("updateAndAddMasterCountryCommunityWise");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PutMapping("/updateAndAddMasterProvinceCommunityWise")
		public ResponseDTO<String> updateAndAddMasterProvinceCommunityWise(@RequestBody MasterProvinceCommunityWiseDTO masterProvinceCommunityWiseDTO,
				HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside updateMasterProvinceCommunityWiseDTO method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.updateAndAddMasterProvinceCommunityWise(masterProvinceCommunityWiseDTO, userDTO));
				responseDTO.setMessage("updateAndAddMasterProvinceCommunityWise");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/getMasterLocationDataUsingCommunityId")
		public ResponseDTO<JSONArray> getMasterLocationDataUsingCommunityId(@RequestBody  GetMasterLocationDataUsingCommunityIdRequest getMasterLocationDataUsingCommunityIdRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterLocationDataUsingCommunityId method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<JSONArray> responseDTO = new ResponseDTO<JSONArray>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterLocationDataUsingCommunityId(getMasterLocationDataUsingCommunityIdRequest, userDTO));

				responseDTO.setMessage("Get Master Location Data Using CommunityId");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	  
		@PutMapping("/updateAndAddMasterDistrictCommunityWise")
		public ResponseDTO<String> updateAndAddMasterDistrictCommunityWise(@RequestBody MasterDistrictCommunityWiseDTO masterDistrictCommunityWiseDTO,
				HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside updateMasterDistrictCommunityWiseDTO method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.updateAndAddMasterDistrictCommunityWise(masterDistrictCommunityWiseDTO, userDTO));
				responseDTO.setMessage("updateAndAddMasterDistrictCommunityWise");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	  
		@PostMapping("/getMasterDistrictCommunitywise")
		public ResponseDTO<List<MasterDistrictCommunitywise>> getMasterDistrictCommunitywise(@RequestBody  MasterDistrictCommunitywiseRequest masterDistrictCommunitywiseRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getMasterDistrictCommunitywise method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<MasterDistrictCommunitywise> > responseDTO = new ResponseDTO<List<MasterDistrictCommunitywise> >();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getMasterDistrictCommunitywise(masterDistrictCommunitywiseRequest, userDTO));

				responseDTO.setMessage("getMasterDistrictCommunitywise");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/addOrganizationForCommunity")
		public ResponseDTO<String> addOrganizationForCommunity(@RequestBody  AddOrganizationForCommunityRequest addOrganizationForCommunityRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside addOrganizationForCommunity method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.addOrganizationForCommunity(addOrganizationForCommunityRequest, userDTO));

				responseDTO.setMessage("Organization Added Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/updateOrganizationForCommunity")
		public ResponseDTO<String> updateOrganizationForCommunity(@RequestBody  UpdateOrganizationForCommunityRequest updateOrganizationForCommunityRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside updateOrganizationForCommunity method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.updateOrganizationForCommunity(updateOrganizationForCommunityRequest, userDTO));

				responseDTO.setMessage("Organization Updated Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/getOrganizationForCommunity")
		public ResponseDTO<GetOrganizationForCommunityResponse> getOrganizationForCommunity(@RequestBody  GetOrganizationForCommunityRequest getOrganizationForCommunityRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getOrganizationForCommunity method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<GetOrganizationForCommunityResponse> responseDTO = new ResponseDTO<GetOrganizationForCommunityResponse>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getOrganizationForCommunity(getOrganizationForCommunityRequest, userDTO));

				responseDTO.setMessage("Organization Data Retrieved Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/updateProgramForCommunity")
		public ResponseDTO<String> updateProgramForCommunity(@RequestBody  UpdateProgramForCommunityRequest updateProgramForCommunityRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside updateProgramForCommunity method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<String> responseDTO = new ResponseDTO<String>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.updateProgramForCommunity(updateProgramForCommunityRequest, userDTO));

				responseDTO.setMessage("Program Updated Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/getProgramFirebaseCounter")
		public ResponseDTO<Map<String,Long>> getProgarmFirebaseCounter(@RequestBody  GetProgarmFirebaseCounterRequest getProgarmFirebaseCounterRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterController - Inside getProgarmFirebaseCounter method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO <Map<String,Long>> responseDTO = new ResponseDTO <Map<String,Long>>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getProgarmFirebaseCounter(getProgarmFirebaseCounterRequest, userDTO));

				responseDTO.setMessage("Program Firebase Counter ran Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		@PostMapping("/removeCacheProgarmFirebaseCounter")
		public ResponseDTO<String> removeCacheProgarmFirebaseCounter(HttpServletResponse httpServletResponse) {

			logger.info("MasterDataController - Inside removeCacheProgarmFirebaseCounter method");
			// TODO: Need to define logic for token generation
					UserDTO userDTO = new UserDTO(); 

					ResponseDTO<String> responseDTO = new ResponseDTO<String>();

					int httpStatusCode;
					if (Objects.nonNull(userDTO)) {
						responseDTO.setData(masterDataService.removegetProgarmFirebaseCounterFromCache());
						responseDTO.setMessage("removeCacheProgarmFirebaseCounter Cache Removal Done");
						httpStatusCode = HttpStatus.OK.value();
					} else {
						httpStatusCode = HttpStatus.UNAUTHORIZED.value();
						responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
					}

					httpServletResponse.setStatus(httpStatusCode);
					responseDTO.setStatus(httpStatusCode);

					return responseDTO;
		}
		
		
		@PostMapping("/getUserDatafromFirebase")
		public ResponseDTO<Map<String, Map<String, Map<String, Object>>>> getUserDatafromFirebase(@RequestBody  GetUserDatafromFirebaseRequest getUserDatafromFirebaseRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterDataController - Inside getUserDatafromFirebase method");

			UserDTO userDTO = new UserDTO();

			ResponseDTO <Map<String, Map<String, Map<String, Object>>>> responseDTO = new ResponseDTO <Map<String, Map<String, Map<String, Object>>>>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getUserDatafromFirebase(getUserDatafromFirebaseRequest, userDTO));

				responseDTO.setMessage("User Firebase Data Retrieved Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("userRewardExcelGeneration")
		public ResponseDTO<UserRewardsExcelGenerationResponse> userRewardExcelGenerationFromFirebase(@RequestBody UserRewardExcelGenerationRequest userRewardExcelGenerationRequest,HttpServletRequest request,
				HttpServletResponse httpServletResponse) {

			logger.info("NasterController - Inside userActivityExcelGeneration method");

			ResponseDTO<UserRewardsExcelGenerationResponse> responseDTO = new ResponseDTO();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(masterDataService.userRewardExcelGenerationFromFirebase(userRewardExcelGenerationRequest, userDTO));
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
		
		@PostMapping("userRewardJsonGeneration")
		public ResponseDTO<List<GetUserDataFromFirebaseResponse>> userRewardJsonGenerationFromFirebase(@RequestBody UserRewardExcelGenerationRequest userRewardExcelGenerationRequest,HttpServletRequest request,
				HttpServletResponse httpServletResponse) {

			logger.info("NasterController - Inside userActivityExcelGeneration method");

			ResponseDTO<List<GetUserDataFromFirebaseResponse>> responseDTO = new ResponseDTO<List<GetUserDataFromFirebaseResponse>>();
			int httpStatusCode;

			UserDTO userDTO = new UserDTO();

			if (Objects.nonNull(userDTO)) {

				String contextPath=request.getSession().getServletContext().getRealPath("/");
				responseDTO.setData(masterDataService.userRewardJsonGenerationFromFirebase(userRewardExcelGenerationRequest, userDTO));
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

		
		
		@PostMapping("/getTopUsersWithPoints")
		public ResponseDTO<List<Map<String, Object>>> getTopUsersWithPoints(@RequestBody GetTopUsersWithPointsRequest getTopUsersWithPointsRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterDataController - Inside topUsersWithPoints method");

			UserDTO userDTO = new UserDTO();

			ResponseDTO <List<Map<String, Object>>> responseDTO = new ResponseDTO <List<Map<String, Object>>>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.getTopUsersWithPoints(getTopUsersWithPointsRequest,userDTO));

				responseDTO.setMessage("Top 10 User Data Retrieved Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/performLuckyDrawWinners")
		public ResponseDTO<List<String>> performLuckyDraw(@RequestBody GetTopUsersWithPointsRequest getTopUsersWithPointsRequest,HttpServletResponse httpServletResponse) {

			logger.info("MasterDataController - Inside topUsersWithPoints method");

			UserDTO userDTO = new UserDTO();

			ResponseDTO <List<String>> responseDTO = new ResponseDTO <List<String>>();

			int httpStatusCode;

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(masterDataService.performLuckyDraw( getTopUsersWithPointsRequest,userDTO));

				responseDTO.setMessage("LuckyDraw winners Retrieved Successfully");

				httpStatusCode = HttpStatus.OK.value();
				
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
		
		
		@PostMapping("/addOrUpdateMasterCountry")
		public ResponseDTO<MasterCountryCommunitywise> addOrUpdateMasterCountry(
		        @RequestBody AddMasterCountryRequest addMasterCountryRequest, HttpServletResponse httpServletResponse) {

		    logger.info("MasterController - Inside addOrUpdateMasterCountry method");

		    ResponseDTO<MasterCountryCommunitywise> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;
		    try {
		        MasterCountryCommunitywise masterCountry = masterDataService.addOrUpdateMasterCountry(addMasterCountryRequest);
		        responseDTO.setData(masterCountry);
		        responseDTO.setMessage("Master Country has been successfully added or updated.");
		        httpStatusCode = HttpStatus.OK.value();
		    } catch (IllegalArgumentException e) {
		        logger.error("Error while adding/updating Master Country: {}", e.getMessage());
		        httpStatusCode = HttpStatus.CONFLICT.value();
		        responseDTO.setMessage(e.getMessage());
		    } catch (Exception e) {
		        logger.error("Unexpected error while adding/updating Master Country: {}", e.getMessage());
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("An error occurred while processing your request.");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}

		
		
		@PostMapping("/addOrUpdateMasterProvince")
		public ResponseDTO<MasterProvinceCommunitywise> addOrUpdateMasterProvince(
		        @RequestBody AddMasterProvinceRequest addMasterProvinceRequest, HttpServletResponse httpServletResponse) {

		    logger.info("MasterController - Inside addOrUpdateMasterProvince method");

		    ResponseDTO<MasterProvinceCommunitywise> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;
		    try {
		        MasterProvinceCommunitywise masterProvince = masterDataService.addOrUpdateMasterProvince(addMasterProvinceRequest);
		        responseDTO.setData(masterProvince);
		        responseDTO.setMessage("Master Province has been successfully added or updated.");
		        httpStatusCode = HttpStatus.OK.value();
		    } catch (IllegalArgumentException e) {
		        logger.error("Error while adding/updating Master Province: {}", e.getMessage());
		        httpStatusCode = HttpStatus.CONFLICT.value();
		        responseDTO.setMessage(e.getMessage());
		    } catch (Exception e) {
		        logger.error("Unexpected error while adding/updating Master Province: {}", e.getMessage());
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("An error occurred while processing your request.");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}

		
		@PostMapping("/addOrUpdateMasterDistrict")
		public ResponseDTO<MasterDistrictCommunitywise> addOrUpdateMasterDistrict(
		        @RequestBody AddMasterDistrictRequest addMasterDistrictRequest, HttpServletResponse httpServletResponse) {

		    logger.info("MasterController - Inside addOrUpdateMasterProvince method");

		    ResponseDTO<MasterDistrictCommunitywise> responseDTO = new ResponseDTO<>();

		    int httpStatusCode;
		    try {
		    	MasterDistrictCommunitywise masterDistrict = masterDataService.addOrUpdateMasterDistrict(addMasterDistrictRequest);
		        responseDTO.setData(masterDistrict);
		        responseDTO.setMessage("Master District has been successfully added or updated.");
		        httpStatusCode = HttpStatus.OK.value();
		    } catch (IllegalArgumentException e) {
		        logger.error("Error while adding/updating Master District: {}", e.getMessage());
		        httpStatusCode = HttpStatus.CONFLICT.value();
		        responseDTO.setMessage(e.getMessage());
		    } catch (Exception e) {
		        logger.error("Unexpected error while adding/updating Master District: {}", e.getMessage());
		        httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
		        responseDTO.setMessage("An error occurred while processing your request.");
		    }

		    httpServletResponse.setStatus(httpStatusCode);
		    responseDTO.setStatus(httpStatusCode);

		    return responseDTO;
		}
		
		
		
		
		
//		@PostMapping("/getUserPointsDatafromFirebase")
//		public ResponseDTO<Map<String, Map<String, Object>>> getUserPointsDatafromFirebase(@RequestBody  GetUserPointsDatafromFirebaseRequest getUserPointsDatafromFirebaseRequest,HttpServletResponse httpServletResponse) {
//
//			logger.info("MasterDataController - Inside getUserDatafromFirebase method");
//
//			UserDTO userDTO = new UserDTO();
//
//			ResponseDTO <Map<String, Map<String, Object>>> responseDTO = new ResponseDTO <Map<String, Map<String, Object>>>();
//
//			int httpStatusCode;
//
//			if (Objects.nonNull(userDTO)) {
//
//				responseDTO.setData(masterDataService.getUserPointsDatafromFirebase(getUserPointsDatafromFirebaseRequest, userDTO));
//
//				responseDTO.setMessage("User Firebase Data Retrieved Successfully");
//
//				httpStatusCode = HttpStatus.OK.value();
//				
//			} else {
//				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
//				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
//			}
//
//			httpServletResponse.setStatus(httpStatusCode);
//			responseDTO.setStatus(httpStatusCode);
//
//			return responseDTO;
//		}
		
		
		 @GetMapping("/getUserwiseUsageFromFirebase")
		    public ResponseEntity<List<Map<String, Object>>> getUserwiseUsage(
		            @RequestParam("communityId") String communityId) {

		        logger.info("UsageController - getUserwiseUsage, communityId={}", communityId);
		        List<Map<String, Object>> data = masterDataService.fetchUserwiseUsageFromFirebase(communityId);
		        return ResponseEntity.ok(data);
		    }
		 
		 @GetMapping("/getActiveUserCountFromFirebase")
		 public ResponseEntity<Map<String, Long>> getActiveUserCountFromFirebase(
		         @RequestParam("communityId") String communityId) {

		     logger.info("UsageController - getUserwiseUsage, communityId={}", communityId);
		     Map<String, Long> data = masterDataService.getActiveUserCountFromFirebase(communityId);
		     return ResponseEntity.ok(data);
		 }

		 
		 @PostMapping("/checkServiceBasedOnRegistration")
		 public ResponseDTO<ServiceBasedOnRegistrationResponse> checkServiceBasedOnRegistration(
		         @RequestBody CheckServiceBasedOnRegistration userCheckForService) {

		     logger.info("ServiceController - Inside checkServiceBasedOnRegistration method");

		     // TODO: Need to define logic for token generation
		     UserDTO userDTO = new UserDTO();

		     ResponseDTO<ServiceBasedOnRegistrationResponse> responseDTO =
		             new ResponseDTO<>();

		     int httpStatusCode;

		     if (Objects.nonNull(userDTO)) {
		         responseDTO.setData(
		        		 masterDataService.checkServiceBasedOnRegistration(userCheckForService)
		         );
		         httpStatusCode = HttpStatus.OK.value();
		     } else {
		         httpStatusCode = HttpStatus.UNAUTHORIZED.value();
		         responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		     }

		     responseDTO.setStatus(httpStatusCode);
		     return responseDTO;
		 }


		
}