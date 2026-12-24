package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class IsTodayMedicineDayRequest {

	private String communityId;
	
	private Long adherenceJobId;
	
	private String currentDate;

}
