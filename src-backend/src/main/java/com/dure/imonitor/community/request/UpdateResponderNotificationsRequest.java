package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class UpdateResponderNotificationsRequest {

	private String communityId;
	private Boolean isEnableResponderNotifications = Boolean.FALSE;
	
}
