package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetAllIndicatorInfoByCommunityIdRequest {

	private String communityId;
	private Long languageId;
}
