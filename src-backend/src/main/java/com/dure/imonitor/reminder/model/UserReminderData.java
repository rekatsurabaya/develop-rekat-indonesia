package com.dure.imonitor.reminder.model;


import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.reminder.pojo.ReminderData;

import lombok.Data;

@Data
@Document(collection = "user_reminderdata")
public class UserReminderData extends BaseDocument{
	
	@Transient
	public static final String SEQUENCE_NAME = "user_reminderdata_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long userId;
	
	private List<ReminderData> reminderData = new ArrayList<>();


}
