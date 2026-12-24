package com.dure.imonitor.user.response;

import java.util.List;

import lombok.Data;

@Data
public class GetReportedUserListResponse {
	private Long userId;
	private String userName;
	private List<String> reportedByList;
	private Integer reportedCount;
	private String reportedMessage;
	private String groupName;
	private String groupStatus;
	
	
	
}
