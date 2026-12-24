package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserCountCountWiseByCommunityIdRequest {
	private String communityId;
	private Long questionId;
}
