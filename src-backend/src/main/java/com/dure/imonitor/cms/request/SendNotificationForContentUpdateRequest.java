package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class SendNotificationForContentUpdateRequest {
	
	private String communityId;
	private Long contentId;
	private String message;

}
