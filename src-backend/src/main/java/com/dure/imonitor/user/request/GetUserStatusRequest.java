package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserStatusRequest {
	
	private String communityId;
	
	private Long userId;

}
