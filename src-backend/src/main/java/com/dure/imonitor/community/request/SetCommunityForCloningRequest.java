package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class SetCommunityForCloningRequest {
	
	private String communityId;
	
	private Boolean isActive;

}
