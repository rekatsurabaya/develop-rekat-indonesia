package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetForumGroupMsgCountForUserByCommunityIdRequest {

	private String communityId;
	private Long userId;
	private Boolean moderatorApprovedUsers = Boolean.FALSE;
	
	
}
