package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityListResponse {

	private String communityId;
	private String communityName;
	private String communityType;
}
