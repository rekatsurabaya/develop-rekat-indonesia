package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetFilterByLocationForCommunityRequest {

	private String communityId;
	private Integer levelId;
	
}
