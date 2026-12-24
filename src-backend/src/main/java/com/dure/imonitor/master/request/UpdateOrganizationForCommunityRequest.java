package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class UpdateOrganizationForCommunityRequest {
	private Long id;
	private String communityId;
	private String name;
	private String logoURL;
	private String website;
	private Boolean isActive = Boolean.TRUE;
}
