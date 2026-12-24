package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetReminderRequest {

	private String communityId;
	private Long userId;
	private String socialUID;
}
