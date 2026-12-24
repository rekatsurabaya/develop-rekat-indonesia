package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class CloneAvatarDataUsingCommunityIdRequest {
	private String communityId;
	private String targetCommunityId;
}
