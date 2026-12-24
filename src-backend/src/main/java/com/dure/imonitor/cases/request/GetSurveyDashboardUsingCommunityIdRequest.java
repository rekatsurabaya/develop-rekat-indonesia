package com.dure.imonitor.cases.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
public class GetSurveyDashboardUsingCommunityIdRequest {
	@JsonInclude(Include.NON_NULL)
	private String communityId;
	@JsonInclude(Include.NON_NULL)
	private Long surveyId;
	@JsonInclude(Include.NON_NULL)
	private String surveyName;
	@JsonInclude(Include.NON_NULL)
	private Long numberOfUsers;
}
