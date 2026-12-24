package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class RaiseJiraIssueForCommunityRequest {
	
	private String communityId;
	
	private String summary;
	
	private String description;

}
