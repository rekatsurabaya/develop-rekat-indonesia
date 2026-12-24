package com.dure.imonitor.reminder.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteReminderRequest {

	   @NotNull
	    private Long reminderId;

	    @NotNull
	    private Long userId;

	    @NotNull
	    private String communityId;
	
}
