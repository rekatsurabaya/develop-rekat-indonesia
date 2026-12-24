package com.dure.imonitor.rasabot.response;

import java.util.List;

import lombok.Data;

@Data
public class GetReminderResponse {

	private List<ReminderDetails> missedReminders;
	
	private List<ReminderDetails> upcomingReminders;
}