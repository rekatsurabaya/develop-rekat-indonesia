package com.dure.imonitor.reminder.request;

import lombok.Data;

@Data
public class AddUserReminderRequest {
	
    private String communityId;
	
	private Long userId;
	
	private String title;
	
	private String description ;
	
	private String frequency;
	
	private String fromDate;
	
	private String toDate;
	
	private String time;

}
