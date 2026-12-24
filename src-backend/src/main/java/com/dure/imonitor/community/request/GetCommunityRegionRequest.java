package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetCommunityRegionRequest {
	
	private String communityId;
	
	private String countryCode;

}
