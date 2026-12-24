package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class AddOrganizationForCommunityRequest {
	private String communityId;
	private String name;
	private String logoURL;
	private String website;
	private Boolean isActive = Boolean.TRUE;
	
}
