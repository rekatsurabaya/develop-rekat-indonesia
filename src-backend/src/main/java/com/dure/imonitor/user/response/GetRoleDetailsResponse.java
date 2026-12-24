package com.dure.imonitor.user.response;

import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetRoleDetailsResponse {

	private Long id;

	private String communityId;
	
	private String roleName;

	private MasterRoleType roleType;
	
	private ComponentList componentList;	
	
	//private RoleSpecificFilters roleSpecificFilters;
	
	private GlobalFilters roleSpecificFilters;
	
	private CmsRoleSpecificFilters cmsRoleSpecificFilters;
	
	private Boolean adminRegRole = false;
	
	private Boolean levelBased = Boolean.FALSE;
	
	private Boolean applicantRegistrationRole=Boolean.FALSE;

	
}
