package com.dure.imonitor.dynamicdashboard.request;

import lombok.Data;

@Data
public class GetConfiguredPageDetailsRequest {

	private String communityId;
	
	private Long componentId;
	
	private Long languageId;
}
