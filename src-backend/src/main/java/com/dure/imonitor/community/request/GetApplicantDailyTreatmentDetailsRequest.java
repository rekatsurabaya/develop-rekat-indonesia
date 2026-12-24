package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetApplicantDailyTreatmentDetailsRequest {


	private String communityId;
	
	private Long userId;
	
	private Long adherenceJobId;
	
	private String currentDate;

	private String socialUID;
}
