package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class AddCalendarReminderForRasaBotRequest {
	
	private String communityId;
	private Integer applicantId;
	private String socialUID;
	private String socialType;
	private String title;
	private String startDate;
	private String endDate;
	private Integer interval;
	private String unit;
	private String description;
	private String query;
	private Double triggerTime;
	private String cronExpression;
	private Boolean isactive = Boolean.TRUE;
}

