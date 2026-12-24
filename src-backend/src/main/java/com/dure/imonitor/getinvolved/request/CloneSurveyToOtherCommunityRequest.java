package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneSurveyToOtherCommunityRequest {

	private String communityId;
	private Long languageId;
	private String targetCommunityId;
	private Long targetLanguageId;
	private List<Long> surveyIdList;
}
