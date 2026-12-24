package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class ReportUserForCommunityRequest {
	
	private String communityId;
	
	private Long userId; 
	
	private Long userReporterId;
	
	private String reportedMessage;
	
	private String groupName;
	
}
