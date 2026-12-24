package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class SurveyBasicDetailsRequest {

	private String communityId;
	private Long surveyId;
	private Boolean limitToApply = false;
	private Integer limitFrom;
	private Integer limitTo;
	
	
}
