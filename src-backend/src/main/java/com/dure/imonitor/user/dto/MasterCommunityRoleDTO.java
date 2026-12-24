package com.dure.imonitor.user.dto;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;
import com.dure.imonitor.user.pojo.RoleSpecificFilters;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class MasterCommunityRoleDTO extends BaseDTO{

	private static final long serialVersionUID = 1L;

	private Long id;

	private String communityId;
	
	private String roleName;

	private MasterRoleType roleType;
	
	private ComponentList componentList;
	
	//private RoleSpecificFilters roleSpecificFilters;
	
	private GlobalFilters roleSpecificFilters;
	
	private CmsRoleSpecificFilters cmsRoleSpecificFilters;
	
	private JSONArray geoLocationFilter;
	
	private Boolean adminRegRole = Boolean.FALSE;
	
	private Boolean levelBased = Boolean.FALSE;
	
	private Boolean applicantRegistrationRole=Boolean.FALSE;
	
	private List<String> caseStatusFiltersforadmins;

}
