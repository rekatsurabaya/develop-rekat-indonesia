package com.dure.imonitor.opendashboard.request;

import java.util.List;

import lombok.Data;

@Data
public class SubCountyOptionRequest {
	private List<Long> questionIds;
	private List<Long> selectedOptions;
	private List<String> serviceQuestionSelectedOptions;
	private Long languageId;
	private String communityId;
	private List<Long> dependentquestionIds;
	private Boolean fromRegistration = Boolean.TRUE;
	
	private Boolean fromSurvey = Boolean.FALSE;

}
