package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class GetNearmeFilterDataByCommunityIdRequest {
	private String communityId;
	private String state;
	private String township;
	private String category;
	private Integer languageId;
}
