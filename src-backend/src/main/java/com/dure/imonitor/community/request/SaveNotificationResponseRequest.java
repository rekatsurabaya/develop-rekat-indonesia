package com.dure.imonitor.community.request;

import java.util.Map;

import lombok.Data;

@Data
public class SaveNotificationResponseRequest {

	private Long dailyJobId;

	private Long adherenceJobId;
	
	private String date;
	
	private Map<Long,MedicineTakenDetails> medicineTakenDetails;
	
	private String comment;
}
