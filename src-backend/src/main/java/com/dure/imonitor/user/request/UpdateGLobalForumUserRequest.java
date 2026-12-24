package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class UpdateGLobalForumUserRequest {

	private Long userId;
	
	private String communityId;
	
	private String userName;
	
	private String communityCountry;
	
	private String avatar;
	
	private String nickName;
}

