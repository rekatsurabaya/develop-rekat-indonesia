package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserAppVersionRequest {
	
	private String communityId;
	
	private Long userId;

}
