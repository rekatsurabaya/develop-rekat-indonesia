package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetUserAdherenceResponseRequest {

	private String communityId;
	
	private Long userId;
	
	private Long adherenceJobId;
	
	private Long languageId;
	
	private String category;
	
	private String subType;
}
