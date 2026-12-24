package com.dure.imonitor.user.request;

import java.util.Map;

import lombok.Data;

@Data
public class UpdateUserDetailsForBotRequest {

	private Long userId;
	
	private String communityId;

	private String socialUID;
	
	private ProfileRequest profile;
	
	private Map<String,String> extensionData;
	
  private Long preferredLanguageId;

}
