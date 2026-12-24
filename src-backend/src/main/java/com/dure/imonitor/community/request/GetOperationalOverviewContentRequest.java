package com.dure.imonitor.community.request;

import lombok.Data;

@Data
public class GetOperationalOverviewContentRequest {
	
	private String communityId;
	private Integer languageId;

}
