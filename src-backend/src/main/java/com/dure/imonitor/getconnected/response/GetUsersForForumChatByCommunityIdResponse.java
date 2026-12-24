package com.dure.imonitor.getconnected.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetUsersForForumChatByCommunityIdResponse {
	private Long id;
    private String userName;
    private String nickName;
    private String avtaar;
    private String roleType;
    private String communityId;
    private String deviceSerialNumber;
    private String fcmId;
}
