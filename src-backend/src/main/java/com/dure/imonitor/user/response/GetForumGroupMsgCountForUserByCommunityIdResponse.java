package com.dure.imonitor.user.response;

import lombok.Data;

@Data
public class GetForumGroupMsgCountForUserByCommunityIdResponse {
	private Long id;
	private String communityId; 
    private Long userId;
    private Integer countOfMsgs;
    private Long groupId;
}
