package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityWiseTemplates;
import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class CommunityRegistrationRequest {

	private String email;
	
	private String name;
	
	private String description;
	
	private String registrationMode = Constants.DEFAULT_REGISTRATION_MODE;
	
	private String degfaultMapView = Constants.DEFAULT_MAP_VIEW;
	
	private String communityVersion = Constants.DEFAULT_COMMUNITY_VERSION;
	
	private List<CommunityWiseTemplates> templateList;

}
