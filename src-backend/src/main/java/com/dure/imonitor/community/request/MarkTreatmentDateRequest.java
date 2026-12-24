package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class MarkTreatmentDateRequest {

	private Long userId;
	
	private String socialUID;
	
	private Long adherenceJobId;
	
	private Long dailyJobId;

	private Integer optionId;

	private String optionValue;

	private String comment;
	
	private String date;

}
