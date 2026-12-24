package com.dure.imonitor.user.request;

import com.dure.imonitor.user.pojo.NotificationIndicator;

import lombok.Data;

@Data
public class GetUserProfileRequest {

	private Long userId;
	
	private String communityId;

	private String socialUID;
	
	private NotificationIndicator notificationIndicator;
}
