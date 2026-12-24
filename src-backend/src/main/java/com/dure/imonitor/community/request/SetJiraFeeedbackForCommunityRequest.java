package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class SetJiraFeeedbackForCommunityRequest {
	
	private String communityId;
	
	private Boolean isJiraFeedback;
	
	private String username;
	
	private String ApiKey;
	
    private String projectKey;
	
	private Long priorityId;
	
	private Long issueId;

}
