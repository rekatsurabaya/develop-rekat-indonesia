package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetParentChildQuestionIdsRequest {
	private String communityId;
	private Long surveyId;
	private Boolean allTypeDataFlag = Boolean.FALSE; 
	private Long sectionId;
	private Long sectionLanguageId;
	private Boolean getSectionWise = Boolean.FALSE;
	private Boolean sectionIdWiseName = Boolean.FALSE;
}
