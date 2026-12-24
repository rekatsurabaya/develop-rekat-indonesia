package com.dure.imonitor.reminder.request;

import lombok.Data;

@Data
public class GetAllRemindersforUserRequest {
	
	private String communityId;
	
	private Long userId;

}
