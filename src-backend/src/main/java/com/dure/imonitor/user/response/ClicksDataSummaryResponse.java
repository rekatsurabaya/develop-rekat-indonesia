package com.dure.imonitor.user.response;

import java.util.Date;

import lombok.Data;

@Data
public class ClicksDataSummaryResponse {

	private String videoLink;
	
	private Long userId;
	
	private String communityId;
	
	private Date startDate;
	
	private Date enddate;
	
	private String message;
	
	//List<ClicksDataSummaryResponse> clicksDataSummary;
	
}
