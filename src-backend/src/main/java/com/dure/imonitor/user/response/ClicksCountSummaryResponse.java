package com.dure.imonitor.user.response;


import lombok.Data;

@Data
public class ClicksCountSummaryResponse {
	
	 private String videoId;
	
	 private Long totalClicksCount;
	
	 private Long uniqueClicksCount;
	 
	 private Long clicksbetweenDates;
	 
	 private String message ;


}