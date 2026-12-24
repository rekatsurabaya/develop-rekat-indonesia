package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class GetUsersForForumChatByCommunityIdRequest {
	private String communityId;
	private Boolean forumChatApproval;
}
