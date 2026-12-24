package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetStateListForNearmeByCommunityIdRequest {
	private String communityId;
	private Integer languageId;
}
