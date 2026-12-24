package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneSurveyToOtherLanguageRequest {

	private String communityId;
	private Long languageId;
	private Long targetLanguageId;
	private List<Long> surveyIdList;
}
