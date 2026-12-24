package com.dure.imonitor.user.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.CmsRoleSpecificFilters;
import com.dure.imonitor.community.pojo.GlobalFilters;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "role_specificContent")
public class RoleSpecificContent {


	@Transient
    public static final String SEQUENCE_NAME = "role_specificContent_sequence";
	
	@Id
	private Long id;
	
	private String communityId;
	
	private String roleName;
	
	private String roleType;
	
	private Long roleId;
	
	//private RoleSpecificFilters roleSpecificFilters;
	
	private GlobalFilters roleSpecificFilters;
	
	private JSONArray geoLocationFilter;

	private CmsRoleSpecificFilters cmsRoleSpecificFilters;

	private Boolean adminRegRole = Boolean.FALSE;

	private Boolean levelBased = Boolean.FALSE;

	private Boolean applicantRegistrationRole = Boolean.FALSE;

	public RoleSpecificContent(long sequence, String communityId, String roleName, String roleType, Long roleId,
            GlobalFilters roleSpecificFilters, JSONArray geoLocationFilter,CmsRoleSpecificFilters cmsRoleSpecificFilters,Boolean adminRegRole,Boolean levelBased, Boolean applicantRegistrationRole ) {
	this.id = sequence;
	this.communityId = communityId;
	this.roleName = roleName;
	this.roleType = roleType;
	this.roleId = roleId;
	this.roleSpecificFilters = roleSpecificFilters;
	this.geoLocationFilter = geoLocationFilter;
	this.cmsRoleSpecificFilters = cmsRoleSpecificFilters;
	this.adminRegRole = adminRegRole;
	this.levelBased = levelBased;
	this.applicantRegistrationRole = applicantRegistrationRole;
	
	}
	

	
}
