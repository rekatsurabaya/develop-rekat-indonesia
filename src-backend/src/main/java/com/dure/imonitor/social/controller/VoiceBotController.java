package com.dure.imonitor.social.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.social.request.AddPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.AddTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.GetPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.GetTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.UpdatePhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.UpdateTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.response.GetPhrasesForVoiceBotResponse;
import com.dure.imonitor.social.response.GetTriggerWordsForVoiceBotResponse;
import com.dure.imonitor.social.service.ChatbotService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = { "/v1.0/voicebot/" })
public class VoiceBotController {
	private static final Logger logger = LogManager.getLogger(VoiceBotController.class);
	
	@Autowired
	ChatbotService chatbotService;
	
	@PostMapping("/getPhrasesForVoiceBot")
	public ResponseDTO<List<GetPhrasesForVoiceBotResponse>> getPhrasesForVoiceBot(
			@RequestBody @Valid GetPhrasesForVoiceBotRequest getPhrasesForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside getPhrasesForVoiceBot method");

		ResponseDTO<List<GetPhrasesForVoiceBotResponse>> responseDTO = new ResponseDTO<List<GetPhrasesForVoiceBotResponse>>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.getPhrasesForVoiceBot(getPhrasesForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_PHRASES_BY_COMPONENT_ID);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addPhrasesForVoiceBot")
	public ResponseDTO<String> addPhrasesForVoiceBot(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddPhrasesForVoiceBotRequest addPhrasesForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside addPhrasesForVoiceBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.addPhrasesForVoiceBot(addPhrasesForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.ADD_PHRASES);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updatePhrasesForVoiceBot")
	public ResponseDTO<String> updatePhrasesForVoiceBot(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid UpdatePhrasesForVoiceBotRequest updatePhrasesForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside updatePhrasesForVoiceBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.updatePhrasesForVoiceBot(updatePhrasesForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.UPDATE_PHRASES);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}
	
	
	@PostMapping("/getTriggerWordsForVoiceBot")
	public ResponseDTO<GetTriggerWordsForVoiceBotResponse> getTriggerWordsForVoiceBot(
			@RequestBody @Valid GetTriggerWordsForVoiceBotRequest getTriggerWordsForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside getTriggerWordsForVoiceBot method");

		ResponseDTO<GetTriggerWordsForVoiceBotResponse> responseDTO = new ResponseDTO<GetTriggerWordsForVoiceBotResponse>();
		int httpStatusCode;

		UserDTO userDTO = new UserDTO();

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.getTriggerWordsForVoiceBot(getTriggerWordsForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.MSG_TRIGGER_WORDS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/addUpdateTriggerWordsForVoiceBot")
	public ResponseDTO<String> addUpdateTriggerWordsForVoiceBot(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid AddTriggerWordsForVoiceBotRequest addTriggerWordsForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside addTriggerWordsForVoiceBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.addUpdateTriggerWordsForVoiceBot(addTriggerWordsForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.ADD_TRIGGER_WORDS);
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PutMapping("/updateTriggerWordsForVoiceBot")
	public ResponseDTO<String> updateTriggerWordsforVoiceBot(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody @Valid UpdateTriggerWordsForVoiceBotRequest updateTriggerWordsForVoiceBotRequest,
			HttpServletResponse httpServletResponse) {

		logger.info("VoiceBotController - Inside updateTriggerWordsforVoiceBot method");

		ResponseDTO<String> responseDTO = new ResponseDTO();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {

			responseDTO.setData(chatbotService.updateTriggerWordsforVoiceBot(updateTriggerWordsForVoiceBotRequest, userDTO));
			responseDTO.setMessage(DashboardMessages.UPDATE_TRIGGER_WORDS);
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
