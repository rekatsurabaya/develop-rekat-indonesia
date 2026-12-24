package com.dure.imonitor.community.request;

import java.util.List;

import lombok.Data;

@Data
public class GetCommunityDetailsRequest {
	
	private List<String> communityIds;

}
