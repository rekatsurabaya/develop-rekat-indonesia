package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class DisruptionRequest {

	String communityId;
	String countryName;
	Long languageId = 1L;
	Boolean communityWise = Boolean.FALSE;
	String identifier = "Disruption";
	
}
