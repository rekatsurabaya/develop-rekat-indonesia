package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class SetUserAppVersionRequest {
	
	private String communityId;
	
	private Long userId;
	
	private String currentAppVersion;

}
