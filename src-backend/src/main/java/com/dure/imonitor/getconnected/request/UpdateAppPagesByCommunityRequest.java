package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class UpdateAppPagesByCommunityRequest {

	private Long id;
	private String communityId;
	private String appPageName;
	private Boolean isactive;
}
