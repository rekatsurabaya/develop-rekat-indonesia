package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class AddIconByCommunityRequest {

	private String communityId;
	private String iconUrl;
	private String iconName;
	private Boolean isactive;
	
}
