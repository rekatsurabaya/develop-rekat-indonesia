package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UnblockUserForCommunityRequest {
	
	private Long userId;
	
	private String communityId;

}
