package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class SetJiraFeeedbackAttachmnetForCommunityRequest {
	
	private String communityId;
	
	private String filePath;
	
	private String issueId;

}
