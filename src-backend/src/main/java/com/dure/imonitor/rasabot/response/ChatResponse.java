package com.dure.imonitor.rasabot.response;

import lombok.Data;

@Data
public class ChatResponse {

	private String userMessage;
	private String botResponse;
	private String messageId;
	private String timeStamp;
}
