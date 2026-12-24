package com.dure.imonitor.getconnected.request;

import com.atlassian.util.concurrent.NotNull;

import lombok.Data;

@Data
public class AddLiveChatDetailsRequest {
	
	@NotNull
	private String communityId;
	
	private String userName;
	private Long userId;
	private String status;
	private Long assignedTo;
	private Boolean isActive;
	private Long channelId;
	private String channelType;
	private String channelName;
	
}
