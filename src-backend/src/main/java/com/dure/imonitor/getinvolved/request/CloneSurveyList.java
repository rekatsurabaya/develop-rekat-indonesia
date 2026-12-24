package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class CloneSurveyList {

	private String communityId;
	private Long languageId;
	private Long surveyId;
	private List<CloneSectionList> sectionList;
	

}
