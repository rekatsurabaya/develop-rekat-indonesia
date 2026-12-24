package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetChildUserForAdherenceRequest {

	private Long userId;
	
	private String socialUID;
	
	private String communityId;
	
}
