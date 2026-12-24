package com.dure.imonitor.social.dto;

import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CalendarRemindersDTO extends BaseDTO{

	private Long id;
	
	private String communityId;

	private Long userId;
	
	private String socialUID;
	
	private String socialType;

	private String title;
	
	private String startDate;  //06-06-2021

	private String endDate;  //10-06-2021

	private String unit;
	
	private String description;
	
	private String query;

	private List<String> days;
	
	private List<String> timeDuration;

	private String cronExpression;
	
	private Boolean isactive = Boolean.TRUE;
	
	private Boolean isCompleted = Boolean.FALSE;

	public CalendarRemindersDTO(Long id, String communityId, Long userId, String socialUID, String socialType,
			String title, String startDate, String endDate, String unit, String description, String query,
			List<String> days, List<String> timeDuration, String cronExpression, Boolean isactive,
			Boolean isCompleted) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.socialUID = socialUID;
		this.socialType = socialType;
		this.title = title;
		this.startDate = startDate;
		this.endDate = endDate;
		this.unit = unit;
		this.description = description;
		this.query = query;
		this.days = days;
		this.timeDuration = timeDuration;
		this.cronExpression = cronExpression;
		this.isactive = isactive;
		this.isCompleted = isCompleted;
	}

	
}