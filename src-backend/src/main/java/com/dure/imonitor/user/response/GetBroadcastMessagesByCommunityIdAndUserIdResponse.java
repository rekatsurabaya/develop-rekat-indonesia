package com.dure.imonitor.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetBroadcastMessagesByCommunityIdAndUserIdResponse {
	private Long id;
	
	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	
	private String broadCastNotifications;
	
	private Long senderUserId;
	
	private Boolean readStatus = Boolean.FALSE;

}
