package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class ChangeRoleTypeUsingCommunityIdRequest {
	private String communityId;
	private String userType;
	private Long roleIdFrom;
	private String roleTypeFrom;
	private Long roleIdTo;
	private String roleTypeTo;
}
