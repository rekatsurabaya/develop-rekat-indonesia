package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetCaseSurveyInfoRequest {

	private Long userId;
	private String communityId;
	private String socialUID;
}
