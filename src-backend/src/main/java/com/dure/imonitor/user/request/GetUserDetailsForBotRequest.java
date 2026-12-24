package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserDetailsForBotRequest {


	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	

}
