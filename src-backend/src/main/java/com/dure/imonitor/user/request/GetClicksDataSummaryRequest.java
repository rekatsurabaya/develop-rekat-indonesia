package com.dure.imonitor.user.request;

import java.util.Date;

import lombok.Data;

@Data
public class GetClicksDataSummaryRequest {
	
	private String videoId;
	
	private Date startDate;
	
	private Date endDate;

}
