package com.dure.imonitor.getinvolved.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.request.SurveyExcelGenerationRequest;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.getinvolved.model.MasterSurveyCategory;
import com.dure.imonitor.getinvolved.model.SurveyWeightageLegends;
import com.dure.imonitor.getinvolved.request.AddSectionAndSectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyCategory;
import com.dure.imonitor.getinvolved.request.AddSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyRequest;
import com.dure.imonitor.getinvolved.request.AddSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.BulkAddSurveyRequest;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.getinvolved.request.CloneMultipleSurveyRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneSurveyToOtherLanguageRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveyRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteSurveySectionRequest;
import com.dure.imonitor.getinvolved.request.EditSectionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditSurveyRequest;
import com.dure.imonitor.getinvolved.request.EditSurveySectionQuestionRequest;
import com.dure.imonitor.getinvolved.request.GetMultipleSectionsWithQueResponseBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetOverallSurveyDataRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsBySurveyAndSectionIdForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetSampleSurveyExcelUNAIDSRequest;
import com.dure.imonitor.getinvolved.request.GetSectionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSectionBySurveyIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyEvidenceCaptureFlagsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyQuestionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsByIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.request.GetSurveyWeightageLegendsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveySectionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeSurveysRequest;
import com.dure.imonitor.getinvolved.request.SetConfiguarationForSurveyRequest;
import com.dure.imonitor.getinvolved.response.DeleteMatserData;
import com.dure.imonitor.getinvolved.response.GetAllSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetMultipleSectionsWithQueResponseBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetOverallSurveyDataResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsBySurveyAndSectionIdForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetSectionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSectionBySurveyIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyEvidenceCaptureFlagsResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyQuestionByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.SampleSurveyExcelResponse;
import com.dure.imonitor.getinvolved.response.SurveyBasedOnRegistrationResponse;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/survey")
public class SurveyController {

	private static final Logger logger = LogManager.getLogger(SurveyController.class);

	// TODO: Need to uncomment once Token is Generated
	/*
	 * @Autowired private TokenManager tokenManager;
	 */

	@Autowired
	private SurveyService surveyService;

	@PostMapping("/addSurveysAndQuestions")
	public ResponseDTO<String> addSurveysAndQuestions(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid BulkAddSurveyRequest bulkAddSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurveysAndQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.addSurveysInBulk(bulkAddSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_AND_QUESTIONS_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addSurvey")
	public ResponseDTO<String> addSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSurveyRequest addSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurvey method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.addSurvey(addSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	
	
	@PostMapping("/addUpdateSurveyCategory")
	public ResponseDTO<String> addUpdateSurveyCategory(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSurveyCategory addUpdateSurveyCategory, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurvey method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			String result = surveyService.addUpdateSurveyCategory(addUpdateSurveyCategory);
			responseDTO.setData(result);
			responseDTO.setMessage(result);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getSurveyCategories")
	public ResponseDTO<List<MasterSurveyCategory>> getSurveyCategories(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSurveyCategory getSurveyCategories, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurvey method");

		ResponseDTO<List<MasterSurveyCategory>> responseDTO = new ResponseDTO<>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSurveyCategories(getSurveyCategories));
			responseDTO.setMessage("Category List");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/addSectionAndSectionQuestion")
	public ResponseDTO<String> addSectionAndSectionQuestion(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSectionAndSectionQuestionRequest addSectionAndSectionQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSectionAndSectionQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(surveyService.addSectionAndSectionQuestion(addSectionAndSectionQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_ADDED_WITH_QUESTION);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addSurveySectionQuestion")
	public ResponseDTO<String> addSurveySectionQuestion(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSurveySectionQuestionRequest addSurveySectionQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurveySectionQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.addSurveySectionQuestion(addSurveySectionQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_QUESTION_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addSurveyDependentQuestions")
	public ResponseDTO<String> addSurveyDependentQuestions(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddSurveyDependentQuestionRequest addSurveyDependentQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurveyDependentQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.addSurveyDependentQuestions(addSurveyDependentQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_DEPENDENT_QUESTIONS_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneSurveyToOtherCommunity")
	public ResponseDTO<String> cloneSurveyToOtherCommunity(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid CloneSurveyToOtherCommunityRequest cloneSurveyToOtherCommunityRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside cloneSurveyToOtherCommunity method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.cloneSurveyToOtherCommunity(cloneSurveyToOtherCommunityRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneSurveyToOtherLanguage")
	public ResponseDTO<String> cloneSurveyToOtherLanguage(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid CloneSurveyToOtherLanguageRequest cloneSurveyToOtherLanguageRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside cloneSurveyToOtherLanguage method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.cloneSurveyToOtherLanguage(cloneSurveyToOtherLanguageRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEYS_CLONED_TO_LANGUAGE);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/editSurvey")
	public ResponseDTO<String> editSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid EditSurveyRequest editSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside editSurvey method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.editSurvey(editSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_UPDATED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/editSection")
	public ResponseDTO<String> editSection(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid EditSectionRequest editSectionRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside editSection method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.editSection(editSectionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_UPDATED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/editSectionQuestion")
	public ResponseDTO<String> editSectionQuestion(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside editSectionQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.editSurveySectionQuestion(editSurveySectionQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_QUESTION_UPDATED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/rearrangeSurveys")
	public ResponseDTO<String> rearrangeSurveys(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid RearrangeSurveysRequest rearrangeSurveysRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside rearrangeSurveys method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.rearrangeSurveys(rearrangeSurveysRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEYS_REARRANGED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/rearrangeSurveySections")
	public ResponseDTO<String> rearrangeSurveySections(
			@RequestBody @Valid RearrangeSurveySectionsRequest rearrangeSurveySectionsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside rearrangeSurveySections method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(surveyService.rearrangeSurveySections(rearrangeSurveySectionsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTIONS_REARRANGED);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/rearrangeSurveySectionQuestions")
	public ResponseDTO<String> rearrangeSurveySectionQuestions(// @RequestHeader(value = "accessToken") String
																// accessToken,
			@RequestBody @Valid RearrangeSurveySectionQuestionsRequest rearrangeSurveySectionQuestionsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside rearrangeSurveySectionQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					surveyService.rearrangeSurveySectionQuestions(rearrangeSurveySectionQuestionsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_QUESTIONS_REARRANGED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyByCommunityId")
	public ResponseDTO<List<GetSurveyByCommunityIdResponse>> getSurveyByCommunityId( // @RequestHeader(value =
																						// "accessToken") String
																						// accessToken,
			@RequestBody @Valid GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveyByCommunityId method");

		ResponseDTO<List<GetSurveyByCommunityIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSurveyByCommunityId(getSurveyByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping("/getAllSurveyByCommunityId")
	public ResponseDTO<List<GetAllSurveyByCommunityIdResponse>> getAllSurveyByCommunityId( // @RequestHeader(value =
																						// "accessToken") String
																						// accessToken,
			@RequestBody @Valid GetSurveyByCommunityIdRequest getSurveyByCommunityIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveyByCommunityId method");

		ResponseDTO<List<GetAllSurveyByCommunityIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getAllSurveyByCommunityId(getSurveyByCommunityIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_BY_COMMUNITY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyById")
	public ResponseDTO<List<GetSurveyByIdResponse>> getSurveyById( // @RequestHeader(value = "accessToken") String
																	// accessToken,
			@RequestBody @Valid GetSurveyByIdRequest getSurveyByIdRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveyById method");

		ResponseDTO<List<GetSurveyByIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSurveyById(getSurveyByIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_BY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSectionBySurveyId")
	public ResponseDTO<List<GetSectionBySurveyIdResponse>> getSectionBySurveyId( // @RequestHeader(value =
																					// "accessToken") String
																					// accessToken,
			@RequestBody @Valid GetSectionBySurveyIdRequest getSectionBySurveyIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSectionBySurveyId method");

		ResponseDTO<List<GetSectionBySurveyIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSectionBySurveyId(getSectionBySurveyIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SECTION_BY_SURVEY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSectionById")
	public ResponseDTO<List<GetSectionByIdResponse>> getSectionById( // @RequestHeader(value = "accessToken") String
																		// accessToken,
			@RequestBody @Valid GetSectionByIdRequest getSectionByIdRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSectionById method");

		ResponseDTO<List<GetSectionByIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSectionById(getSectionByIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SECTION_BY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveySectionQuestionsBySectionId")
	public ResponseDTO<List<GetSurveySectionQuestionsBySectionIdResponse>> getSurveySectionQuestionsBySectionId( // @RequestHeader(value
																													// =
																													// "accessToken")
																													// String
																													// accessToken,
			@RequestBody @Valid GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveySectionQuestionsBySectionId method");

		ResponseDTO<List<GetSurveySectionQuestionsBySectionIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService
					.getSurveySectionQuestionsBySectionId(getSurveySectionQuestionsBySectionIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyQuestionsForDashboard")
	public ResponseDTO<List<GetSurveySectionQuestionsBySectionIdResponse>> getSurveyQuestionsForDashboard( // @RequestHeader(value
																											// =
																											// "accessToken")
																											// String
																											// accessToken,
			@RequestBody @Valid GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveyQuestionsForDashboard method");

		ResponseDTO<List<GetSurveySectionQuestionsBySectionIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					surveyService.getSurveyQuestionsForDashboard(getSurveySectionQuestionsBySectionIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveySectionQuestionsById")
	public ResponseDTO<List<GetSurveySectionQuestionsByIdResponse>> getSurveySectionQuestionsById( // @RequestHeader(value
																									// = "accessToken")
																									// String
																									// accessToken,
			@RequestBody @Valid GetSurveySectionQuestionsByIdRequest getSurveySectionQuestionsByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveySectionQuestionsById method");

		ResponseDTO<List<GetSurveySectionQuestionsByIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(
					surveyService.getSurveySectionQuestionsById(getSurveySectionQuestionsByIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_SECTION_QUESTIONS_BY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteSurvey")
	public ResponseDTO<String> deleteSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid DeleteSurveyRequest deleteSurveyRequest, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside deleteSurvey method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.deleteSurvey(deleteSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_DELETED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteSurveySection")
	public ResponseDTO<String> deleteSurveySection(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid DeleteSurveySectionRequest deleteSurveySectionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside deleteSurveySection method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.deleteSurveySection(deleteSurveySectionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_DELETED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteSurveySectionQuestion")
	public ResponseDTO<String> deleteSurveySectionQuestion(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid DeleteSurveySectionQuestionRequest deleteSurveySectionQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside deleteSurveySectionQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.deleteSurveySectionQuestion(deleteSurveySectionQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_QUESTION_DELETED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/deleteSurveySectionDependentQuestion")
	public ResponseDTO<String> deleteSurveySectionDependentQuestion(// @RequestHeader(value = "accessToken") String
																	// accessToken,
			@RequestBody @Valid DeleteSurveySectionDependentQuestionRequest deleteSurveySectionDependentQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside deleteSurveySectionDependentQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService
					.deleteSurveySectionDependentQuestion(deleteSurveySectionDependentQuestionRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_SECTION_DEPENDENT_QUESTION_DELETED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/editSurveyDependentQuestions")
	public ResponseDTO<String> editSurveyDependentQuestions(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid EditSurveyDependentQuestionRequest editSurveyDependentQuestionsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside editSurveyDependentQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO
					.setData(surveyService.editSurveyDependentQuestions(editSurveyDependentQuestionsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_DEPENDENT_QUESTIONS_UPDATED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getSurveyQuestionById")
	public ResponseDTO<List<GetSurveyQuestionByIdResponse>> getSurveyQuestionById( // @RequestHeader(value =
																					// "accessToken") String
																					// accessToken,
			@RequestBody @Valid GetSurveyQuestionByIdRequest getSurveyQuestionByIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getSurveyQuestionById method");

		ResponseDTO<List<GetSurveyQuestionByIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getSurveyQuestionById(getSurveyQuestionByIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_SECTION_QUESTIONS_BY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneSurveyQuestions")
	public ResponseDTO<String> cloneSurveyQuestions(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid CloneSurveyQuestionsRequest cloneSurveyQuestionsRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("GetInvolvedController - Inside cloneSurveyQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.cloneSurveyQuestions(cloneSurveyQuestionsRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/cloneMultipleSurvey")
	public ResponseDTO<String> cloneMultipleSurvey(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody CloneMultipleSurveyRequest cloneMultipleSurveyRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("GetInvolvedController - Inside cloneMultipleSurvey method");

		ResponseDTO<String> responseDTO = new ResponseDTO<String>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.cloneMultipleSurvey(cloneMultipleSurveyRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEYS_CLONED_TO_COMMUNITY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getQuestionsBySurveyAndSectionIdForAllLanguage")
	public ResponseDTO<GetQuestionsBySurveyAndSectionIdForAllLanguageResponse> getQuestionsBySurveyAndSectionIdForAllLanguage( // @RequestHeader(value
																																// =
																																// "accessToken")
																																// String
																																// accessToken,
			@RequestBody @Valid GetQuestionsBySurveyAndSectionIdForAllLanguageRequest getQuestionsBySurveyAndSectionIdForAllLanguageRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("GetInvolvedController - Inside getQuestionsBySurveyAndSectionIdForAllLanguage method");

		ResponseDTO<GetQuestionsBySurveyAndSectionIdForAllLanguageResponse> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getQuestionsBySurveyAndSectionIdForAllLanguage(
					getQuestionsBySurveyAndSectionIdForAllLanguageRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/archiveSurveys")
	public ResponseDTO<DeleteMatserData> deleteSurveys(@RequestBody DeleteMatserData deleteMatserData,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside archiveSurveys method");

		ResponseDTO<DeleteMatserData> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {
			if (deleteMatserData.getSurveyIds().size() > 0)
				surveyService.archiveMasterSurveys(deleteMatserData.getSurveyIds());
			responseDTO.setMessage(AppMessages.MSG_DELETE_SURVEY);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getMultipleSectionsWithQueResponseBySurveyId")
	public ResponseDTO<List<GetMultipleSectionsWithQueResponseBySurveyIdResponse>> getMultipleSectionsWithQueResponseBySurveyId( // @RequestHeader(value =
																					// "accessToken") String
																					// accessToken,
			@RequestBody @Valid GetMultipleSectionsWithQueResponseBySurveyIdRequest getMultipleSectionsWithQueResponseBySurveyIdRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside getMultipleSectionsWithQueResponseBySurveyId method");

		ResponseDTO<List<GetMultipleSectionsWithQueResponseBySurveyIdResponse>> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.getMultipleSectionsWithQueResponseBySurveyId(getMultipleSectionsWithQueResponseBySurveyIdRequest, userDTO));
			responseDTO.setMessage(AppMessages.MSG_GET_SECTION_BY_SURVEY_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	@PostMapping(value="/addSurveysAndQuestionsByJsonFile", consumes = {"multipart/form-data"})
	public ResponseDTO<String> addSurveysAndQuestionsByJsonFile(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestParam("jsonFile") MultipartFile file,
			@RequestParam String communityId,
			@RequestParam Long surveyId, HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside addSurveysAndQuestions method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {
			responseDTO.setData(surveyService.addSurveysAndQuestionsByJsonFile(file,communityId,surveyId, userDTO));
			responseDTO.setMessage(AppMessages.MSG_SURVEY_AND_QUESTIONS_ADDED);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	   @PostMapping("/setConfiguarationForSurvey")
	    public ResponseDTO<String> setConfiguarationForSurvey(//@RequestHeader(value = "accessToken") String accessToken,
	                                             @RequestBody @Valid SetConfiguarationForSurveyRequest setConfiguarationForSurveyRequest,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("SurveyController - Inside setConfiguarationForService method");

	        ResponseDTO<String> responseDTO = new ResponseDTO();
	        int httpStatusCode;

	        //TODO: Need to uncomment once Token is Generated
	        UserDTO userDTO = new UserDTO(); //tokenManager.getUser(accessToken);

	        if(Objects.nonNull(userDTO)) {

	            responseDTO.setData(surveyService.setConfiguarationForSurvey(setConfiguarationForSurveyRequest, userDTO));
	            responseDTO.setMessage("survey configuration set successfully");
	            httpStatusCode = HttpStatus.OK.value();

	        } else {
	            httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	            responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	        }

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }
	   
	   @PostMapping("/getSurveyEvidenceCaptureFlags")
		public ResponseDTO<GetSurveyEvidenceCaptureFlagsResponse> getSurveyEvidenceCaptureFlags(@RequestBody GetSurveyEvidenceCaptureFlagsRequest getSurveyEvidenceCaptureFlagsRequest,
				HttpServletResponse httpServletResponse){
			
			logger.info("SurveyController - Inside getSurveyEvidenceCaptureFlags method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<GetSurveyEvidenceCaptureFlagsResponse> responseDTO = new ResponseDTO<GetSurveyEvidenceCaptureFlagsResponse>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(surveyService.getSurveyEvidenceCaptureFlags(getSurveyEvidenceCaptureFlagsRequest, userDTO));
				responseDTO.setMessage("Evidence flags retrieved successfully");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
			
			
		}
	
	   @PostMapping("/addSurveyWeightageLegends")
		public ResponseDTO<String> addSurveyWeightageLegends(// @RequestHeader(value = "accessToken") String accessToken,
				@RequestBody @Valid AddSurveyWeightageLegendsRequest addSurveyWeightageLegendsRequest, HttpServletResponse httpServletResponse) {

			logger.info("SurveyController - Inside addSurveyWeightageLegends method");

			ResponseDTO<String> responseDTO = new ResponseDTO();
			int httpStatusCode;

			// TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(surveyService.addSurveyWeightageLegends(addSurveyWeightageLegendsRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_SURVEY_AND_QUESTIONS_ADDED);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}
	   
	   @PostMapping("/getSurveyWeightageLegends")
		public ResponseDTO<List<SurveyWeightageLegends>> getSurveyWeightageLegends(@RequestBody GetSurveyWeightageLegendsRequest getSurveyWeightageLegendsRequest,
				HttpServletResponse httpServletResponse){
			
			logger.info("SurveyController - Inside getSurveyEvidenceCaptureFlags method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<List<SurveyWeightageLegends>> responseDTO = new ResponseDTO<List<SurveyWeightageLegends>>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(surveyService.getSurveyWeightageLegends(getSurveyWeightageLegendsRequest, userDTO));
				responseDTO.setMessage("Evidence flags retrieved successfully");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
			
			
		}
	   @PostMapping("/getSampleSurveyExcel")
		public ResponseDTO<SampleSurveyExcelResponse> getSampleSurveyExcel(
				HttpServletResponse httpServletResponse){
			
			logger.info("SurveyController - Inside getSampleSurveyExcel method");

			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<SampleSurveyExcelResponse> responseDTO = new ResponseDTO<SampleSurveyExcelResponse>();

			int httpStatusCode;
			if (Objects.nonNull(userDTO)) {
				responseDTO.setData(surveyService.getSampleSurveyExcel(userDTO));
			//	responseDTO.setMessage("Evidence flags retrieved successfully");
				httpStatusCode = HttpStatus.OK.value();
			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
			
			
		}

	   
	   @PostMapping("/getSampleSurveyExcelUNAIDS")
	 		public ResponseDTO<SampleSurveyExcelResponse> getSampleSurveyExcelUNAIDS(@RequestBody GetSampleSurveyExcelUNAIDSRequest getSampleSurveyExcelUNAIDSRequest,
	 				HttpServletResponse httpServletResponse){
	 			
	 			logger.info("SurveyController - Inside getSampleSurveyExcelUNAIDS method");

	 			// TODO: Need to define logic for token generation
	 			UserDTO userDTO = new UserDTO();

	 			ResponseDTO<SampleSurveyExcelResponse> responseDTO = new ResponseDTO<SampleSurveyExcelResponse>();

	 			int httpStatusCode;
	 			if (Objects.nonNull(userDTO)) {
	 				responseDTO.setData(surveyService.getSampleSurveyExcelUNAIDS(getSampleSurveyExcelUNAIDSRequest,userDTO));
	 			//	responseDTO.setMessage("Evidence flags retrieved successfully");
	 				httpStatusCode = HttpStatus.OK.value();
	 			} else {
	 				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	 				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	 			}

	 			httpServletResponse.setStatus(httpStatusCode);
	 			responseDTO.setStatus(httpStatusCode);

	 			return responseDTO;


	 		}


	   @PostMapping("/checkSurveyBasedOnRegistration")
	 		public ResponseDTO<SurveyBasedOnRegistrationResponse> checkSurveyBasedOnRegistration( @RequestBody CheckSurveyBasedOnRegistration userCheckForSurvey){

	 			logger.info("SurveyController - Inside checkSurveyBasedOnRegistration method");

	 			// TODO: Need to define logic for token generation
	 			UserDTO userDTO = new UserDTO();

	 			ResponseDTO<SurveyBasedOnRegistrationResponse> responseDTO = new ResponseDTO<SurveyBasedOnRegistrationResponse>();

	 			int httpStatusCode;
	 			if (Objects.nonNull(userDTO)) {
	 				responseDTO.setData(surveyService.checkSurveyBasedOnRegistration(userCheckForSurvey));
	 			//	responseDTO.setMessage("Evidence flags retrieved successfully");
	 				httpStatusCode = HttpStatus.OK.value();
	 			} else {
	 				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
	 				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	 			}
	 			responseDTO.setStatus(httpStatusCode);

	 			return responseDTO;
	 			
	 			
	 		}
	   
		@PostMapping("/getOverallSurveyData")
		public ResponseDTO<List<GetOverallSurveyDataResponse>> getOverallSurveyData(@RequestBody @Valid GetOverallSurveyDataRequest getOverallSurveyDataRequest,
				HttpServletResponse httpServletResponse) {

			logger.info("SurveyController - Inside getOverallSurveyData method");

			ResponseDTO<List<GetOverallSurveyDataResponse>> responseDTO = new ResponseDTO<List<GetOverallSurveyDataResponse>>();
			int httpStatusCode;

			// TODO: Need to uncomment once Token is Generated
			UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

			if (Objects.nonNull(userDTO)) {

				responseDTO.setData(surveyService.getOverallSurveyData(getOverallSurveyDataRequest, userDTO));
				responseDTO.setMessage(AppMessages.MSG_GET_SURVEY_BY_COMMUNITY_ID);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.UNAUTHORIZED.value();
				responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
			}

			httpServletResponse.setStatus(httpStatusCode);
			responseDTO.setStatus(httpStatusCode);

			return responseDTO;
		}

	@PostMapping("/downloadSurveyQuestionExcel")
	public ResponseEntity<ByteArrayResource> downloadSurveyQuestionExcel(@RequestBody @Valid SurveyExcelGenerationRequest excelGenerationRequest){
		byte[] bytes = surveyService.downloadSurveyQuestionExcel(excelGenerationRequest);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
		headers.setContentDispositionFormData("attachment", "SurveyQuestion.xlsx");
		headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

		return ResponseEntity.ok().headers(headers).body(new ByteArrayResource(bytes));
	}
	
	@PostMapping("/updateMultiSectionDependency")
	public ResponseDTO<String> updateMultiSectionDependency(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid EditSurveySectionQuestionRequest editSurveySectionQuestionRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("SurveyController - Inside editSectionQuestion method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(surveyService.updateMultiSectionDependency(editSurveySectionQuestionRequest, userDTO));
			responseDTO.setMessage("MultiDependency Updated");
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

}	