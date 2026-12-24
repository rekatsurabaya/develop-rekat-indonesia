package com.dure.imonitor.cases.request;

import java.util.Date;

import lombok.Data;

@Data
public class GetTreatmentAdherenceTrendChartDataRequest {
	
	private String communityId;
	
	private Long surveyId;
	
	private Date startDate;
	
	private Date endDate;

}
