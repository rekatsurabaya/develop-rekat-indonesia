package com.dure.imonitor.social.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.social.dto.CalendarRemindersDTO;

import lombok.Data;

@Data
@Document(collection = "calendar_reminders")
public class CalendarReminders extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "calendar_reminders_sequence";

	@Id
	@Indexed(unique = true)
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

	public CalendarReminders(Long id, String communityId, Long userId, String socialUID, String socialType,
			String title, String startDate, String endDate, String unit, String description, String query, List<String> days,
			List<String> timeDuration, Boolean isactive, Boolean isCompleted) {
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
		this.isactive = isactive;
		this.isCompleted = isCompleted;
	}
	
	
	public CalendarRemindersDTO getCalendarRemindersDTO() {
		return new CalendarRemindersDTO(id, communityId, userId, socialUID, socialType,
				 title,  startDate, endDate,  unit,  description,  query,
				days,  timeDuration,  cronExpression, isactive,
				 isCompleted);
	}
}