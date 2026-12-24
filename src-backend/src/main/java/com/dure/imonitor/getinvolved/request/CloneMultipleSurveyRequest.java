package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneMultipleSurveyRequest {

	private String targetCommunityId;
	private Long languageId;
	private List<CloneSurveyList> surveyList;
	
	
}
