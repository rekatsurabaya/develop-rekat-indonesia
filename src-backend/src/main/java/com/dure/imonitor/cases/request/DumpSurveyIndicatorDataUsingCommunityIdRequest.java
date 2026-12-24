package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class DumpSurveyIndicatorDataUsingCommunityIdRequest {
	private String communityId;
	private Long languageId;
}
