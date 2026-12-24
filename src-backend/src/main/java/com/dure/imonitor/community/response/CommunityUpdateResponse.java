package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class CommunityUpdateResponse {

	private String id;
	
	private String name;
	
	private String email;
	
	private String project;
	
	private String communityType;
	
	private String summary;
	
	private Object communityLanguageLinking;
	
	private String defaultMapView;
	
	private String helpDeskNo;
	
	private String logo;
	
	private String communityMobileUrl;
	
	private JSONArray locationMappedCommunity;
	
	private Boolean authFlag;
	
}
