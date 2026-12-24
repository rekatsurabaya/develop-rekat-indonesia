package com.dure.imonitor.paymentgateway.request;

import lombok.Data;

@Data
public class GetUserListByMaxSurveyRequest {

	private String communityId;
	private Integer limit;
	private Long surveyId;
}
