package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.ExternalUser;
import com.dure.imonitor.user.pojo.LocationDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddApplicantResponse {

	private Long userId;

	private String userName;
	
	private String communityId;
	
	private CommunicationDetails communicationDetails;
	
	private Long preferredLanguageId;
	
	private Long roleId;

	private String roleName;

	private String roleType;
	
	private String userType;
	
	private ComponentList component;
	
	private LocationDetails locationDetails;
	
	private ExternalUser externalUser;
	
	private Boolean externalUserFlag;
	
	private boolean skip;
	
	public AddApplicantResponse(Long userId, String communityId, CommunicationDetails communicationDetails,
			Long preferredLanguageId, Long roleId, String roleName, String roleType, String userType,
			ComponentList component, LocationDetails locationDetails, ExternalUser externalUser,
			Boolean externalUserFlag, boolean skip) {
		super();
		this.userId = userId;
		this.communityId = communityId;
		this.communicationDetails = communicationDetails;
		this.preferredLanguageId = preferredLanguageId;
		this.roleId = roleId;
		this.roleName = roleName;
		this.roleType = roleType;
		this.userType = userType;
		this.component = component;
		this.locationDetails = locationDetails;
		this.externalUser = externalUser;
		this.externalUserFlag = externalUserFlag;
		this.skip = skip;
	}
	
	
}
