package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetAdminRegRolesRequest {

	private String communityId;
	
	private Boolean levelBased = Boolean.FALSE;
}
