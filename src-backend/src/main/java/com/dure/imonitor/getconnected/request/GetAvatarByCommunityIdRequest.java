package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class GetAvatarByCommunityIdRequest {

	private String communityId;
	private Boolean isactive;
}
