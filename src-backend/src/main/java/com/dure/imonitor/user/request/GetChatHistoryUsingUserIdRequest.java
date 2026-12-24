package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetChatHistoryUsingUserIdRequest {
	private String communityId;
	private Long msgRecieverUserId;
	private String type;
	
}
