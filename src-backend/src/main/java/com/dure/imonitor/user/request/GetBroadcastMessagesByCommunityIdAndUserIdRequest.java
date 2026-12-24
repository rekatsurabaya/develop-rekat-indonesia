package com.dure.imonitor.user.request;

import lombok.Data;

@Data

public class GetBroadcastMessagesByCommunityIdAndUserIdRequest {

	private String communityId;
	private Long userId;
	private String socialUID;
}
