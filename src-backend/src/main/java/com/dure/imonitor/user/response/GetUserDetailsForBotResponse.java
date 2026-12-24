package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.Profile;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONObject;

@Data
@AllArgsConstructor
public class GetUserDetailsForBotResponse {
	
	private String communityId;

	private Long userId;
	
	private String socialUID;
	
	private Profile profile;
	
	private JSONObject extensionData;
}
