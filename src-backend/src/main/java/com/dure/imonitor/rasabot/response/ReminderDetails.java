package com.dure.imonitor.rasabot.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReminderDetails {

	private Long reminderId;

	private String title;

	private String description;
	
	private String query;
	
	private String triggerTime;  // 09:00 AM  9.30
	
	private String unit;

	private String Date;
}
