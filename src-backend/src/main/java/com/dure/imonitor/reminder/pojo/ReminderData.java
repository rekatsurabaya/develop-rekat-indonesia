package com.dure.imonitor.reminder.pojo;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Transient;

import lombok.Data;

@Data
public class ReminderData {
	
	@Transient
	public static final String SEQUENCE_NAME = "reminderdata_sequence";
	
	private Long reminderId;
	
	private String title;
	
	private String description ;
	
	private String frequency;
	
	private String fromDate;
	
	private String toDate;
	
	private String time;
	
	private LocalDateTime createdDate;

}
