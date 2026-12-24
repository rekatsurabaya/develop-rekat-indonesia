package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetTypesByCommunityIdRequest {
	private String communityId;
	private Boolean isactive;
	private Boolean alltypes;
	
}
