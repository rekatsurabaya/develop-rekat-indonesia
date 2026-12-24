package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetGlobalFiltersForCommunityRequest {
	
	private String communityId;
	
	private Long languageId;

}
