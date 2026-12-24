package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDetailsForCalendar {

	private Long adherenceJobId; 
 	
	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	
	private String channel;
	
	private Long regimentId;
	
	private String startDate;
	
	private String endDate;
}
