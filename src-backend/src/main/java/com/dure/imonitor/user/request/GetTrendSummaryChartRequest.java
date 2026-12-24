package com.dure.imonitor.user.request;

import java.time.LocalDate;

import lombok.Data;

@Data
public class GetTrendSummaryChartRequest {
	
	private String communityId;
	
	//@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDate startDate;
	
	//@JsonFormat(pattern = Constants.DATE_FORMAT)
	private LocalDate endDate;
	
	private Boolean daily = Boolean.TRUE;
	
	

}
