package com.dure.imonitor.community.response;

import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommunityRegistrationResponse {

	private String communityId;
	
	private String communityName;
	
	private String userName;
	
	private MasterRoleType masterRoleType;

	private Long roleId;
	
	private String roleName;
	
	private ComponentList component;
}
