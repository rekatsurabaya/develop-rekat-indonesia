package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetCohortCountRequest {

	private String communityId;
	private Long healthworkerId;
	
}
