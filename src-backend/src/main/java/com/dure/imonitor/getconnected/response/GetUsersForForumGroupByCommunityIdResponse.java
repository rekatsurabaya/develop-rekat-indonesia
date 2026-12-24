package com.dure.imonitor.getconnected.response;

import lombok.Data;

@Data
public class GetUsersForForumGroupByCommunityIdResponse {

	 	private Long id;
	    private String userName;
	    private String nickName;
	    private String communityId;
	    private String fcmId;
	    private Boolean isactive;
	    private Boolean forumGroupApproved;
	    private long roleId;
	    private String roleType;
}
