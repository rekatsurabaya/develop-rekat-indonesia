package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetCalenderRemainderRegistrationForDashboardRequest {

	private String communityId;
	private Long languageId;
	private String questionCategory;
	private String questionLevel;
}