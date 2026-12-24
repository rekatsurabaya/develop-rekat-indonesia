package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetTreatmentPlanRequest {

	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	
}
