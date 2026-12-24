package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class CheckForumChatIsApprovedRequest {

	private Long userId;
	private String communityId;
	private Long forumId;
	private String forumLabel;
	
}
