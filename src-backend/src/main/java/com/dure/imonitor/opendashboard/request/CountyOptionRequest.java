package com.dure.imonitor.opendashboard.request;

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CountyOptionRequest {
	private String communityId;
	private Long languageId;
	private Boolean fromRegistration = Boolean.TRUE;
	
	//For Role Based Filter
	private Set<Long> questionIds;
	private Set<String> selectedOption;
	private Set<Object> selectedValues;
	//
	
	private List<QuestionOptionPair> filters;
	private Boolean fromSurvey = Boolean.FALSE;
}
