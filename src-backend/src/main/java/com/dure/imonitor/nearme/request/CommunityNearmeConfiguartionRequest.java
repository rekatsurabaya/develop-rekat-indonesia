package com.dure.imonitor.nearme.request;

import java.util.List;

import lombok.Data;

@Data
public class CommunityNearmeConfiguartionRequest {

	private String communityId;
	private List<String> communityNearmeConfig;
	private Integer distance;
	
}
