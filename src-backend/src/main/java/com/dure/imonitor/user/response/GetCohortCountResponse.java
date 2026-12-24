package com.dure.imonitor.user.response;

import lombok.Data;

@Data
public class GetCohortCountResponse {


	private String cohortName;
	private Long surveySubmittedUsers;
	private Long surveyNotSubmittedUsers;
	private Long total;
	private Long roleId;
	private Long surveyId;
	
	
	
	public GetCohortCountResponse(Object object, long totalUsers, long surveyCount, long l, long id, Long surveyId2) {
		// TODO Auto-generated constructor stub
	}
}
