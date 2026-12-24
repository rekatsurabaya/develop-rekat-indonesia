package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class SearchUserByNameRequest {
	
	private String communityId;
	
	private Long userId;
	
	private String username;

}
