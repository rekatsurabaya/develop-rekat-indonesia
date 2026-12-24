package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class DeactivateReminderRequest {

	private Long reminderId;

	private Boolean isactive;
}
