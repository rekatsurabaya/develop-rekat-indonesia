package com.dure.imonitor.reminder.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EditReminderRequest {
	
	    @NotNull
	    private Long reminderId;
	    
	    @NotNull
	    private Long userId;
	    
	    @NotNull
	    private String communityId;
	    
	    private String title;
	    
	    private String description;
	    
	    private String frequency;
	    
	    private String fromDate;
	    
	    private String toDate;
	    
	    private String time;

}
