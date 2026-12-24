package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class AddAppPagesByCommunityRequest {

	private String communityId;
	private String appPageName;
	private Boolean isactive;
}
