package com.dure.imonitor.user.request;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class GetUserActivityRequest {

	
	private String communityId;
	
	 @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fromDate;
	 
	 @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date toDate;
	 
	private Integer limitFrom;
	 
	private Integer limitTo;
	
	
}
