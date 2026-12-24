package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class CommunityListForCloningRequest {

	private String communityId;
	private Boolean isActive;
}
