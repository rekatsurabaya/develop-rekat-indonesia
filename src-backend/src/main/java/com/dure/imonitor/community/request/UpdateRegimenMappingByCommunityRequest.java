package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class UpdateRegimenMappingByCommunityRequest {

	private String communityId;
	
	private Long regimenId;
}
