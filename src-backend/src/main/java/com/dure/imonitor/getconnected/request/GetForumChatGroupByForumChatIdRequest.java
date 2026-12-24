package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class GetForumChatGroupByForumChatIdRequest {
	
	private String communityId;
	private Long forumchatid;

}
