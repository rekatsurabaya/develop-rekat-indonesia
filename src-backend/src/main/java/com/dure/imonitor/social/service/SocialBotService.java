package com.dure.imonitor.social.service;

import java.util.List;

import com.dure.imonitor.social.dto.LLMRequest;
import com.dure.imonitor.social.model.LLMRequestResponse;
import com.dure.imonitor.social.request.VerifyUserRequest;
import com.dure.imonitor.user.dto.UserDTO;


public interface SocialBotService {

	Object verifyUser(VerifyUserRequest verifyUserRequest, UserDTO userDTO);

	Object callAndSaveLLM(LLMRequest request);

	List<LLMRequestResponse> getUserChat(LLMRequest request);

	Object clearChatHistory(LLMRequest request);
	

}
