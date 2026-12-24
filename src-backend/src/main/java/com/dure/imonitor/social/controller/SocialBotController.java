package com.dure.imonitor.social.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.social.dto.LLMRequest;
import com.dure.imonitor.social.model.LLMRequestResponse;
import com.dure.imonitor.social.request.VerifyUserRequest;
import com.dure.imonitor.social.service.SocialBotService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = {"/v2.0/socialChannel/"})
public class SocialBotController {
	
	private static final Logger logger = LogManager.getLogger(SocialBotController.class);
	
	@Autowired
	private SocialBotService socialBotService;
	
	@PostMapping(value={"/verifyUser","/"})
	public ResponseDTO<Object> verifyUser(// @RequestHeader(value = "accessToken") String accessToken,
			@RequestBody VerifyUserRequest verifyUserRequest, HttpServletResponse httpServletResponse) {
		{
			logger.info("SocialBotController - Inside verifyUser method");
			// TODO: Need to define logic for token generation
			UserDTO userDTO = new UserDTO();

			ResponseDTO<Object> responseDTO = new ResponseDTO<>();

			int httpStatusCode;

			if (verifyUserRequest != null) {
				if (Objects.nonNull(userDTO)) {
					responseDTO.setData(socialBotService.verifyUser(verifyUserRequest, userDTO));
					responseDTO.setMessage(AppMessages.MSG_ADDED_CASESET_SURVEY);
					httpStatusCode = HttpStatus.OK.value();
				} else {
					httpStatusCode = HttpStatus.UNAUTHORIZED.value();
					responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
				}
			} else {
				logger.info("empty input parameters");
				responseDTO.setData("Failure");
				responseDTO.setMessage("Failure");
				httpStatusCode = HttpStatus.OK.value();
				httpServletResponse.setStatus(httpStatusCode);
				responseDTO.setStatus(httpStatusCode);
			}
			return responseDTO;

		}

	}
	
    @PostMapping("/completions")
    public ResponseEntity<?> complete(@RequestBody LLMRequest request) {
        return ResponseEntity.ok(socialBotService.callAndSaveLLM(request));
    }
    
    @PostMapping("/getUserChat")
    public ResponseEntity<List<LLMRequestResponse>> getUserChat(@RequestBody LLMRequest request) {
        return ResponseEntity.ok(socialBotService.getUserChat(request));
    }
    
	
    @PostMapping("/clearChatHistory")
    public ResponseEntity<?> clearChatHistory(@RequestBody LLMRequest request) {
        return ResponseEntity.ok(socialBotService.clearChatHistory(request));
    }
	
	
}
