package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class MarkMissedDatesRequest {

	private Long userId;
	
	private String socialUID;
	
	private Long adherenceJobId;
	
	private String startDate;
	
	private String endDate;
	
	private String communityId;
	
	private Integer optionId;
	
	private String optionValue;
	
	private String medicineSpecificComment;

	private String comment;
}
