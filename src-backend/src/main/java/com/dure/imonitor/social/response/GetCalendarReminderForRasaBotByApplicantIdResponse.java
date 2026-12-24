package com.dure.imonitor.social.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCalendarReminderForRasaBotByApplicantIdResponse {

	private Long id;
	
	private String communityId;
	
	private Long applicantId;

    private String title;

    private String startDate;
    
    private String endDate;
    
    private String unit; 
    
    private String description;
    
    private String query;
    
	private List<String> triggerTime;
	
	private String cronExpression;
    
 	
}
