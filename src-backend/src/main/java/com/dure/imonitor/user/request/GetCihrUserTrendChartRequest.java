package com.dure.imonitor.user.request;

import java.util.Date;

import lombok.Data;

@Data
public class GetCihrUserTrendChartRequest {

	private Integer year;
	private  Date from;
	private String communityId;
	private Long surveyId;
	
}
