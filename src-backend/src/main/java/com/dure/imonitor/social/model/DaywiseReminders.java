package com.dure.imonitor.social.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import lombok.Data;

@Data
@Document(collection = "calendar_daywiseReminders")
public class DaywiseReminders extends BaseDocument {

	private static final long serialVersionUID = 1L;

	@Transient
	public static final String SEQUENCE_NAME = "daywisereminders_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private Long reminderId;

	private String date;

	private String timeDuration;

	private Boolean isactive = Boolean.TRUE;

	private Boolean isTriggered = Boolean.FALSE;

	private Boolean isExecuted = Boolean.FALSE;

	public DaywiseReminders(Long id, Long reminderId, String date, String timeDuration) {
		super();
		this.id = id;
		this.reminderId = reminderId;
		this.date = date;
		this.timeDuration = timeDuration;
	}

	public DaywiseReminders() {
	}

}