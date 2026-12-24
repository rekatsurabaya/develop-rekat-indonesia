package com.dure.imonitor.rasabot.response;

import java.util.List;

import lombok.Data;

@Data
public class RasaUserChatResponse {

	private String userId;
	private List<ChatResponse> chatResponse;
}
