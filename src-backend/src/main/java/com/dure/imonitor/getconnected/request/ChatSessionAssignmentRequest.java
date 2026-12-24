package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class ChatSessionAssignmentRequest {
	
	private String communityId;
	private Long assignedToUserId;
	private Long chatId;
	
	

}
