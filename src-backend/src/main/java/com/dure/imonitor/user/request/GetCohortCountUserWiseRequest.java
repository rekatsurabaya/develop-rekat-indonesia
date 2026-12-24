package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetCohortCountUserWiseRequest {
	
	private String communityId;
	private Long roleId;
	private Long healthworkerId;
	private Long surveyId;
	private Boolean limitToApply = false;
	private Integer limitFrom;
	private Integer limitTo;
}
