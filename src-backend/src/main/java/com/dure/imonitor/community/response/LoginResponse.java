package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

	
	private String communityId;
	
	private Long userId;

	private String userName;

	private MasterRoleType masterRoleType;

	private Long roleId;

	private String roleName;

	private ComponentList componentList;

	private String name;
	
	private String email;
	
	private List<CommunityLanguageLinking> communityLanguageLinking;
	
	private String logo;
	
	private Boolean firstTimeLogin;

	private Boolean isTemplateConfigured;
	
	private NearmeDetails nearmeDetails;
	
	private String communityMobileUrl;

	private Boolean levelBased ;
	
	private Boolean enableEscalation;
	
	
	
	


	
}


